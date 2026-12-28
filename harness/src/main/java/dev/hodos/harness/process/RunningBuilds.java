package dev.hodos.harness.process;

import dev.hodos.harness.port.ProcessRow;
import dev.hodos.harness.seam.Agents;
import dev.hodos.harness.seam.RunningWork;
import dev.hodos.harness.verb.Context;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class RunningBuilds implements RunningWork {

  // The launcher exports it, so whatever a session starts carries it.
  private static final String LOOP_PID = "HODOS_LOOP_PID";
  private static final Pattern WORK =
      Pattern.compile("GradleWrapperMain|GradleWorkerMain|gradlew|hodos-loop --(commit-)?gate");
  private static final Pattern TEST = Pattern.compile("GradleWorkerMain|Gradle Test Executor");
  // A process whose argv merely mentions a build, such as an agent's prompt, runs none.
  private static final Pattern RUNNER = Pattern.compile("java|sh|bash|zsh|gradlew|hodos-loop");
  private static final int COMMAND_CHARS = 120;

  private final Context context;
  private final Agents agents;
  private final Stopper stopper;

  public RunningBuilds(Context context, Agents agents) {
    this.context = context;
    this.agents = agents;
    this.stopper = new Stopper(context.ports().machine(), context.ports().pause());
  }

  @Override
  public List<String> running() {
    return busy().stream().map(RunningBuilds::line).toList();
  }

  @Override
  public List<String> orphans() {
    return context.ports().machine().processes().stream()
        .filter(row -> row.parent() == 1)
        .filter(row -> runner(row) && TEST.matcher(row.command()).find())
        .filter(this::ours)
        .map(RunningBuilds::line)
        .toList();
  }

  @Override
  public List<Long> stopDetached() {
    String loop = context.state().read("pid").orElse("");
    if (loop.isEmpty()) {
      return List.of();
    }
    ProcessTree tree = new ProcessTree(context.ports().machine().processes());
    Pattern marker = Pattern.compile("(^| )" + LOOP_PID + "=" + Pattern.quote(loop) + "( |$)");
    List<Long> owned = agents.processes();
    return stopper.stop(
        tree.rows().stream()
            .filter(row -> marker.matcher(row.environment()).find())
            .filter(row -> !tree.under(row.pid(), Long.parseLong(loop)))
            .map(ProcessRow::pid)
            .filter(Predicate.not(owned::contains))
            .toList());
  }

  @Override
  public List<Long> stopRunning() {
    return stopper.stop(busy().stream().map(ProcessRow::pid).toList());
  }

  // The shell that runs the asking verb is no work the verb waits for, whatever its line names.
  private List<ProcessRow> busy() {
    List<Long> owned = agents.processes();
    ProcessTree tree = new ProcessTree(context.ports().machine().processes());
    long self = context.ports().machine().self();
    return tree.rows().stream()
        .filter(row -> runner(row) && WORK.matcher(row.command()).find())
        .filter(this::ours)
        .filter(row -> !owned.contains(row.pid()))
        .filter(row -> !tree.under(self, row.pid()))
        .toList();
  }

  // In the repository or one of its worktrees; an unreadable directory counts.
  private boolean ours(ProcessRow row) {
    return row.directory().isEmpty() || Path.of(row.directory()).startsWith(context.repository());
  }

  private static boolean runner(ProcessRow row) {
    String executable = row.command().split("\\s+", 2)[0];
    return RUNNER.matcher(executable.substring(executable.lastIndexOf('/') + 1)).matches();
  }

  private static String line(ProcessRow row) {
    String command = row.command();
    int chars = Math.min(COMMAND_CHARS, command.codePointCount(0, command.length()));
    return "  %d %s %s"
        .formatted(
            row.pid(),
            row.directory().isEmpty() ? "cwd unreadable" : row.directory(),
            command.substring(0, command.offsetByCodePoints(0, chars)));
  }
}
