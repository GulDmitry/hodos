package dev.hodos.harness.agent;

import dev.hodos.harness.process.ProcessTree;
import dev.hodos.harness.process.Stopper;
import dev.hodos.harness.seam.Agents;
import dev.hodos.harness.verb.Context;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

// The spawned agents of the loop: a folder each under local/loop/agents, files only, so a
// restarted loop finds them as they were.
public final class AgentRegistry implements Agents {

  private final Context context;
  private final Stopper stopper;

  public AgentRegistry(Context context) {
    this.context = context;
    this.stopper = new Stopper(context.ports().machine(), context.ports().pause());
  }

  public Path folder(String task) {
    return context.state().file("agents").resolve(task);
  }

  @Override
  public List<String> live() {
    ProcessTree tree = tree();
    return tasks().stream().filter(task -> running(task, tree)).toList();
  }

  @Override
  public List<Long> processes() {
    ProcessTree tree = tree();
    return tasks().stream()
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
    return tasks().stream()
        .filter(task -> pid(task) > 0 && !tree.alive(pid(task)))
        .filter(task -> read(task, "reported").isEmpty())
        .toList();
  }

  public String line(String task) {
    return "%s finished model=%s started=%s report: backlog task view %s --plain (notes); log %s"
        .formatted(
            task,
            read(task, "model").orElse("?"),
            read(task, "started").orElse("?"),
            task,
            folder(task).resolve("log"));
  }

  // An earlier run's files of the task go, so its old report is not read again.
  public void reset(String task) {
    Path folder = folder(task);
    try {
      if (Files.isDirectory(folder)) {
        try (Stream<Path> files = Files.list(folder)) {
          for (Path file : files.toList()) {
            Files.delete(file);
          }
        }
      }
      Files.createDirectories(folder);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot reset " + folder, e);
    }
  }

  public void write(String task, String name, String value) {
    Path file = folder(task).resolve(name);
    try {
      Files.createDirectories(file.getParent());
      Files.writeString(file, value + "\n", StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }

  private Optional<String> read(String task, String name) {
    Path file = folder(task).resolve(name);
    try {
      return Files.isRegularFile(file)
          ? Optional.of(Files.readString(file, StandardCharsets.UTF_8).strip())
          : Optional.empty();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  // A reported agent is not running, though another process may have taken its pid since.
  private boolean running(String task, ProcessTree tree) {
    return read(task, "reported").isEmpty() && pid(task) > 0 && tree.alive(pid(task));
  }

  private long pid(String task) {
    return read(task, "pid").map(Long::parseLong).orElse(0L);
  }

  private ProcessTree tree() {
    return new ProcessTree(context.ports().machine().processes());
  }

  private List<String> tasks() {
    Path root = context.state().file("agents");
    if (!Files.isDirectory(root)) {
      return List.of();
    }
    try (Stream<Path> children = Files.list(root)) {
      return children
          .filter(Files::isDirectory)
          .map(child -> child.getFileName().toString())
          .sorted()
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + root, e);
    }
  }
}
