package dev.hodos.adapter.process;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

public final class Program {

  private final String name;
  private final Lookup lookup;
  private final Duration limit;

  public Program(String name, List<Path> path, Duration limit) {
    this(name, new Lookup(path, List.of(), false), limit);
  }

  private Program(String name, Lookup lookup, Duration limit) {
    this.name = name;
    this.lookup = lookup;
    this.limit = limit;
  }

  public static Program command(List<String> command, Duration limit) {
    return new Program(
        command.getFirst(), new Lookup(List.of(), command.subList(1, command.size()), true), limit);
  }

  public Optional<Run> run(Path folder, List<String> arguments) {
    return run(folder, arguments, Options.DEFAULT);
  }

  public Optional<Run> run(Path folder, List<String> arguments, Options options) {
    if (lookup.exact()) {
      return started(folder, name, arguments, options);
    }
    return lookup.path().stream()
        .map(each -> each.resolve(name))
        .filter(Files::isRegularFile)
        .filter(Files::isExecutable)
        .findFirst()
        .flatMap(executable -> started(folder, executable.toString(), arguments, options));
  }

  private Optional<Run> started(
      Path folder, String executable, List<String> arguments, Options options) {
    Path output = created(".out");
    Path error = created(".err");
    try {
      ProcessBuilder builder =
          new ProcessBuilder(
                  Stream.concat(
                          Stream.of(executable),
                          Stream.concat(lookup.leading().stream(), arguments.stream()))
                      .toList())
              .directory(folder.toFile());
      builder.environment().putAll(options.environment());
      if (options.keep()) {
        builder.redirectOutput(output.toFile()).redirectError(error.toFile());
      } else {
        builder
            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
            .redirectError(ProcessBuilder.Redirect.DISCARD);
      }
      return finished(builder.start(), options, output, error);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot run " + executable, e);
    } finally {
      remove(output);
      remove(error);
    }
  }

  private Path created(String suffix) {
    try {
      return Files.createTempFile("hodos-" + Path.of(name).getFileName(), suffix);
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

  // Restoring the interrupt flag is the one way to honour a thread's interruption.
  @SuppressWarnings("PMD.DoNotUseThreads")
  private Optional<Run> finished(Process process, Options options, Path output, Path error)
      throws IOException {
    feed(process, options.input());
    try {
      if (!process.waitFor(limit.toMillis(), TimeUnit.MILLISECONDS)) {
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly().waitFor();
        return Optional.of(new Run(-1, "", "", true));
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new UncheckedIOException(
          new InterruptedIOException("Interrupted while " + name + " ran"));
    }
    return Optional.of(
        new Run(
            process.exitValue(),
            options.keep() ? Files.readString(output, StandardCharsets.UTF_8) : "",
            options.keep() ? Files.readString(error, StandardCharsets.UTF_8) : "",
            false));
  }

  // The child may exit before it reads its input; its exit code tells what happened.
  private static void feed(Process process, String input) {
    try (OutputStream stdin = process.getOutputStream()) {
      stdin.write(input.getBytes(StandardCharsets.UTF_8));
    } catch (IOException _) {
      return;
    }
  }

  private record Lookup(List<Path> path, List<String> leading, boolean exact) {

    Lookup {
      path = List.copyOf(path);
      leading = List.copyOf(leading);
    }
  }

  public record Run(int exit, String output, String error, boolean stopped) {}

  public record Options(String input, Map<String, String> environment, boolean keep) {

    public static final Options DEFAULT = new Options("", Map.of(), true);

    public Options {
      environment = Map.copyOf(environment);
    }
  }
}
