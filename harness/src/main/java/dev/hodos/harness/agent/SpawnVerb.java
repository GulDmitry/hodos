package dev.hodos.harness.agent;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.seam.ContextLoad;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Loop;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(name = "--spawn", aliases = "-S")
public final class SpawnVerb implements Callable<Integer> {

  private static final String USAGE =
      "usage: hodos-loop --spawn <task> <brief-file> [--model <m>] [--effort <e>] [--cwd <dir>]"
          + " [--done <command>]";
  private static final String FOOTER =
      """


      ---
      Implement, never only plan. When the work is committed, exit: the loop records what was committed and
      its check itself. Run
      `backlog task edit TASK --append-notes "OPEN QUESTIONS: <one line>"` once. Nobody answers questions:
      take your recommendation, write it `Decided: ... (chosen unasked)` and go on; stop only before an
      outside effect (a push, a delete, a publish, a spend), the blocker in the same notes.
      """;

  private final Loop loop;

  @Parameters(index = "0", paramLabel = "<task>")
  private String task = "";

  @Parameters(index = "1", paramLabel = "<brief-file>")
  private Path brief = Path.of("");

  @Option(names = "--model")
  private String model = "";

  @Option(names = "--effort")
  private String effort = "";

  @Option(names = "--cwd")
  private @Nullable Path cwd;

  @Option(names = "--done")
  private String done = "";

  public SpawnVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    Context context = loop.context();
    String key = task.toUpperCase(Locale.ROOT);
    if (!key.matches(Pattern.quote(context.config().taskPrefix()) + "-\\d+")) {
      return refuse(USAGE);
    }
    String text = Files.isRegularFile(brief) ? read(brief) : "";
    Optional<String> refusal = refusal(key, text);
    if (refusal.isPresent()) {
      return refuse(refusal.get());
    }
    Optional<Path> worktree =
        Optional.ofNullable(cwd)
            .or(() -> new TaskWorktree(context).of(key))
            .filter(Files::isDirectory);
    if (worktree.isEmpty()) {
      return refuse(
          "hodos-loop --spawn: no worktree for %s (a branch %s-<slug>); cut it first or pass --cwd."
              .formatted(key, key.toLowerCase(Locale.ROOT)));
    }
    return start(context, key, text, worktree.get());
  }

  private Optional<String> refusal(String key, String text) {
    if (text.isBlank()) {
      return Optional.of(
          "hodos-loop --spawn: brief %s is missing or holds no text; %s starts no agent."
              .formatted(brief, key));
    }
    List<String> live = loop.agents().live();
    if (live.contains(key)) {
      return Optional.of("hodos-loop --spawn: %s already has a running agent.".formatted(key));
    }
    // The session's own background agents take slots too, so one machine-wide limit holds.
    int session = loop.sessionLoad().load().map(ContextLoad::running).orElse(0);
    return loop.room().refusal(live.size() + session);
  }

  private int start(Context context, String key, String text, Path worktree) {
    AgentRegistry registry = new AgentRegistry(context);
    registry.files().reset(key);
    String prompt = text + FOOTER.replace("TASK", key);
    registry.files().write(key, "brief", prompt);
    registry.files().write(key, "worktree", worktree.toString());
    Outcome head = context.ports().repo().git(worktree, List.of("rev-parse", "HEAD"));
    registry.files().write(key, "base", head.output().strip());
    if (!done.isEmpty()) {
      registry.files().write(key, "done", done);
    }
    Path log = registry.files().folder(key).resolve("log");
    long pid = context.ports().agent().headless(worktree, flags(), prompt, log);
    registry.files().write(key, "pid", Long.toString(pid));
    registry.files().write(key, "model", model.isEmpty() ? "default" : model);
    registry.files().write(key, "started", context.ports().clock().instant().toString());
    context
        .terminal()
        .out()
        .printf(
            "hodos-loop --spawn: %s running as pid %d model=%s in %s; log %s; its report lands in"
                + " the task's notes (read: hodos-loop --reports).%n",
            key, pid, model.isEmpty() ? "default" : model, worktree, log);
    context.terminal().out().flush();
    return 0;
  }

  private List<String> flags() {
    List<String> flags = new ArrayList<>(loop.context().config().sessionFlags());
    flags.addAll(List.of("--settings", loop.context().state().file("settings.json").toString()));
    if (!model.isEmpty()) {
      flags.addAll(List.of("--model", model));
    }
    if (!effort.isEmpty()) {
      flags.addAll(List.of("--effort", effort));
    }
    return flags;
  }

  private int refuse(String line) {
    loop.context().terminal().err().println(line);
    loop.context().terminal().err().flush();
    return 2;
  }

  private static String read(Path file) {
    try {
      return Files.readString(file, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
