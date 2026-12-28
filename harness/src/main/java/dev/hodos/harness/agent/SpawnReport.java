package dev.hodos.harness.agent;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.verb.Context;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// The note of a finished agent, written by the loop from git and the done command, so the agent
// writes none and a number in it is never a claim.
final class SpawnReport {

  private static final Duration LIMIT = Duration.ofMinutes(30);
  private static final String UNKNOWN = "unknown";

  private final Context context;
  private final AgentFiles files;

  SpawnReport(Context context, AgentFiles files) {
    this.context = context;
    this.files = files;
  }

  void write(String task) {
    Optional<Path> tree = files.read(task, "worktree").map(Path::of);
    String branch =
        tree.map(folder -> git(folder, "rev-parse", "--abbrev-ref", "HEAD")).orElse(UNKNOWN);
    String commits = tree.map(folder -> commits(task, folder)).orElse(UNKNOWN);
    Optional<String> done = files.read(task, "done");
    String exit =
        done.isPresent() && tree.isPresent()
            ? Integer.toString(run(done.get(), tree.get()).exit())
            : "none";
    context
        .ports()
        .board()
        .note(
            task,
            "Report: branch=%s commits=%s done=%s exit=%s"
                .formatted(branch, commits, done.orElse("none"), exit));
  }

  private String commits(String task, Path tree) {
    Optional<String> base = files.read(task, "base").filter(sha -> !sha.isEmpty());
    if (base.isEmpty()) {
      return UNKNOWN;
    }
    String log = git(tree, "log", "--format=%h %s", base.get() + "..HEAD");
    return log.isEmpty() ? "none" : String.join("; ", log.lines().toList());
  }

  private String git(Path tree, String... arguments) {
    return context.ports().repo().git(tree, List.of(arguments)).output().strip();
  }

  private Outcome run(String command, Path tree) {
    return context
        .ports()
        .programs()
        .run(new Program(List.of("sh", "-c", command), tree, Map.of(), "", LIMIT));
  }
}
