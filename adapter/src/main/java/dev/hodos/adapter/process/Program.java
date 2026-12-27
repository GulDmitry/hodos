package dev.hodos.adapter.process;

import java.io.IOException;
import java.io.InputStream;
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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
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
    try {
      ProcessBuilder builder =
          new ProcessBuilder(
                  Stream.concat(
                          Stream.of(executable),
                          Stream.concat(lookup.leading().stream(), arguments.stream()))
                      .toList())
              .directory(folder.toFile());
      builder.environment().putAll(options.environment());
      if (!options.keep()) {
        builder
            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
            .redirectError(ProcessBuilder.Redirect.DISCARD);
      }
      return finished(builder.start(), options);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot run " + executable, e);
    }
  }

  // Output passes through pipes drained as the run goes and never touches a file: a run may print a
  // credential.
  // Restoring the interrupt flag is the one way to honour a thread's interruption.
  @SuppressWarnings("PMD.DoNotUseThreads")
  private Optional<Run> finished(Process process, Options options) {
    CompletableFuture<String> output = drained(options.keep(), process::getInputStream);
    CompletableFuture<String> error = drained(options.keep(), process::getErrorStream);
    feed(process, options.input());
    try {
      if (!process.waitFor(limit.toMillis(), TimeUnit.MILLISECONDS)) {
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly().waitFor();
        return Optional.of(new Run(-1, "", "", true));
      }
      return Optional.of(new Run(process.exitValue(), output.get(), error.get(), false));
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      InterruptedIOException interrupted =
          new InterruptedIOException("Interrupted while " + name + " ran");
      interrupted.initCause(e);
      throw new UncheckedIOException(interrupted);
    } catch (ExecutionException e) {
      throw new UncheckedIOException(new IOException("Cannot read the output of " + name, e));
    }
  }

  private CompletableFuture<String> drained(boolean keep, Supplier<InputStream> stream) {
    if (!keep) {
      return CompletableFuture.completedFuture("");
    }
    return CompletableFuture.supplyAsync(() -> {
      try (InputStream in = stream.get()) {
        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
      } catch (IOException e) {
        throw new UncheckedIOException("Cannot read the output of " + name, e);
      }
    });
  }

  // The child may exit before it reads its input; its exit code tells what happened.
  private static boolean feed(Process process, String input) {
    try (OutputStream stdin = process.getOutputStream()) {
      stdin.write(input.getBytes(StandardCharsets.UTF_8));
      return true;
    } catch (IOException _) {
      return false;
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
