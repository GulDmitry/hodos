package dev.hodos.harness.agent;

import dev.hodos.harness.verb.Context;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

// One folder per agent under local/loop/agents, files only.
public final class AgentFiles {

  private final Context context;

  public AgentFiles(Context context) {
    this.context = context;
  }

  public Path folder(String task) {
    return context.state().file("agents").resolve(task);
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

  public Optional<String> read(String task, String name) {
    Path file = folder(task).resolve(name);
    try {
      return Files.isRegularFile(file)
          ? Optional.of(Files.readString(file, StandardCharsets.UTF_8).strip())
          : Optional.empty();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  public List<String> tasks() {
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
