package dev.hodos.harness.agent;

import dev.hodos.harness.process.ProcessTree;
import dev.hodos.harness.process.Stopper;
import dev.hodos.harness.seam.Agents;
import dev.hodos.harness.verb.Context;
import java.util.List;

// The spawned agents of the loop: a folder each under local/loop/agents, files only, so a
// restarted loop finds them as they were.
public final class AgentRegistry implements Agents {

  private final Context context;
  private final Stopper stopper;
  private final AgentFiles files;

  public AgentRegistry(Context context) {
    this.context = context;
    this.files = new AgentFiles(context);
    stopper = new Stopper(context.ports().machine(), context.ports().pause());
  }

  public AgentFiles files() {
    return files;
  }

  @Override
  public List<String> live() {
    ProcessTree tree = tree();
    return files.tasks().stream().filter(task -> running(task, tree)).toList();
  }

  @Override
  public List<Long> processes() {
    ProcessTree tree = tree();
    return files.tasks().stream()
        .filter(task -> running(task, tree))
        .flatMap(task -> tree.below(pid(task)).stream())
        .toList();
  }

  @Override
  public List<Long> stop() {
    return stopper.stop(processes());
  }

  // Finished since the last read: started, its process gone, not yet reported.
  public List<String> unread() {
    ProcessTree tree = tree();
    return files.tasks().stream()
        .filter(task -> pid(task) > 0 && !tree.alive(pid(task)))
        .filter(task -> files.read(task, "reported").isEmpty())
        .toList();
  }

  public String line(String task) {
    return "%s finished model=%s started=%s report: backlog task view %s --plain (notes); log %s"
        .formatted(
            task,
            files.read(task, "model").orElse("?"),
            files.read(task, "started").orElse("?"),
            task,
            files.folder(task).resolve("log"));
  }

  // A reported agent is not running, though another process may have taken its pid since.
  private boolean running(String task, ProcessTree tree) {
    return files.read(task, "reported").isEmpty() && pid(task) > 0 && tree.alive(pid(task));
  }

  private long pid(String task) {
    return files.read(task, "pid").map(Long::parseLong).orElse(0L);
  }

  private ProcessTree tree() {
    return new ProcessTree(context.ports().machine().processes());
  }
}
