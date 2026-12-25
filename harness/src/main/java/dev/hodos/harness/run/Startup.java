package dev.hodos.harness.run;

import dev.hodos.harness.budget.Limits;
import dev.hodos.harness.budget.LimitsMode;
import dev.hodos.harness.budget.Verdict;
import dev.hodos.harness.gate.CommitGate;
import dev.hodos.harness.launch.Pace;
import dev.hodos.harness.launch.PaceFile;
import dev.hodos.harness.session.LoopPrompt;
import dev.hodos.harness.state.StateDir;
import dev.hodos.harness.verb.Context;
import java.io.PrintWriter;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

// A loop's start: on its branch only; a fresh loop sets its start commit, pace and budget, a
// restarted one keeps its predecessor's.
final class Startup {

  // The launcher writes it before it starts the JVM again after an unexpected end.
  static final String RESTARTING = "restarting";

  private final Context context;

  Startup(Context context) {
    this.context = context;
  }

  // 0 when the loop may run, else its exit.
  int open(Invocation invocation) {
    PrintWriter err = context.terminal().err();
    String branch = context.config().branch();
    if (!context.ports().repo().branch().equals(branch)) {
      err.println("hodos-loop: not on " + branch);
      err.flush();
      return 2;
    }
    StateDir state = context.state();
    boolean restarted = state.read(RESTARTING).isPresent();
    state.remove(RESTARTING);
    err.println(
        "hodos-loop: start mode=" + invocation.mode() + " restart=" + (restarted ? "yes" : "no"));
    if (!restarted) {
      state.remove(SessionLoop.INTERRUPTED);
      invocation.message().ifPresent(message -> state.write("pending", message));
      // Commits an earlier loop left ungated stay in this batch.
      state.write("start", new CommitGate(context).batchStart() + "\n");
      new PaceFile(state).write(Pace.named(invocation.pace()).orElse(Pace.BALANCED));
      Verdict budget =
          new Limits(context)
              .run(
                  LimitsMode.flagged(invocation.budgetOption()).orElse(LimitsMode.START),
                  invocation.budgetValue());
      budget.lines().forEach(err::println);
      if (budget.exit() != 0) {
        err.flush();
        return 2;
      }
    }
    state.remove("gated");
    state.remove("done");
    state.write("mode", invocation.mode() + "\n");
    state.write("settings.json", settings() + "\n");
    new LoopPrompt(context).write(invocation.mode());
    err.flush();
    return 0;
  }

  // The session's question hook, named by the repository's path: no tracked file holds it.
  private String settings() {
    JsonMapper mapper = JsonMapper.builder().build();
    ObjectNode hook = mapper.createObjectNode();
    hook.put("type", "command");
    hook.put("command", context.repository().resolve("harness/bin/question-guard").toString());
    ObjectNode matcher = mapper.createObjectNode();
    matcher.put("matcher", "AskUserQuestion");
    matcher.putArray("hooks").add(hook);
    ObjectNode root = mapper.createObjectNode();
    root.putObject("hooks").putArray("PreToolUse").add(matcher);
    return mapper.writeValueAsString(root);
  }
}
