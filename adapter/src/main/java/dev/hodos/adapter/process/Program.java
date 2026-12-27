package dev.hodos.adapter.process;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

public final class Program {

  private final String name;
  private final List<Path> path;
  private final Duration limit;

  public Program(String name, List<Path> path, Duration limit) {
    this.name = name;
    this.path = List.copyOf(path);
    this.limit = limit;
  }

  public Optional<Run> run(Path folder, List<String> arguments) {
    return path.stream()
        .map(each -> each.resolve(name))
        .filter(Files::isRegularFile)
        .filter(Files::isExecutable)
        .findFirst()
        .flatMap(executable -> started(folder, executable, arguments));
  }

  private Optional<Run> started(Path folder, Path executable, List<String> arguments) {
    Path output = created(".out");
    Path error = created(".err");
    try {
      return finished(
          new ProcessBuilder(
                  Stream.concat(Stream.of(executable.toString()), arguments.stream()).toList())
              .directory(folder.toFile())
              .redirectOutput(output.toFile())
              .redirectError(error.toFile())
              .start(),
          output,
          error);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot run " + executable, e);
    } finally {
      remove(output);
      remove(error);
    }
  }

  private Path created(String suffix) {
    try {
      return Files.createTempFile("hodos-" + name, suffix);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot create a file for the output of " + name, e);
    }
  }

  // A leftover temporary file must not hide the failure of the run it served.
  private static void remove(Path file) {
    try {
      Files.deleteIfExists(file);
    } catch (IOException _) {
      return;
    }
  }

  private Optional<Run> finished(Process process, Path output, Path error) throws IOException {
    process.getOutputStream().close();
    try {
      if (!process.waitFor(limit.toMillis(), TimeUnit.MILLISECONDS)) {
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly().waitFor();
        return Optional.of(new Run(-1, "", "", true));
      }
    } catch (InterruptedException e) {
      throw new IllegalStateException("Interrupted while " + name + " ran", e);
    }
    return Optional.of(
        new Run(
            process.exitValue(),
            Files.readString(output, StandardCharsets.UTF_8),
            Files.readString(error, StandardCharsets.UTF_8),
            false));
  }

  public record Run(int exit, String output, String error, boolean stopped) {}
}
