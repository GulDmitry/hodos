package dev.hodos.harness.host;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.port.Programs;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.ProcessBuilder.Redirect;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public final class HostPrograms implements Programs {

  private static final File NOWHERE = new File("/dev/null");

  // The interrupt flag is restored: the one way to honour a thread's interruption.
  @SuppressWarnings("PMD.DoNotUseThreads")
  @Override
  public Outcome run(Program program) {
    Path output = temporary("out");
    Path error = temporary("err");
    try {
      Process process =
          builder(program).redirectOutput(output.toFile()).redirectError(error.toFile()).start();
      process.getOutputStream().write(program.input().getBytes(StandardCharsets.UTF_8));
      process.getOutputStream().close();
      boolean stopped = !process.waitFor(program.limit().toMillis(), TimeUnit.MILLISECONDS);
      if (stopped) {
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly().waitFor();
      }
      return new Outcome(
          process.exitValue(),
          Files.readString(output, StandardCharsets.UTF_8),
          Files.readString(error, StandardCharsets.UTF_8),
          stopped);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot run " + program.command(), e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted while " + program.command() + " ran", e);
    } finally {
      remove(output);
      remove(error);
    }
  }

  // The interrupt flag is restored: the one way to honour a thread's interruption.
  @SuppressWarnings("PMD.DoNotUseThreads")
  @Override
  public int attached(Program program) {
    try {
      return builder(program).inheritIO().start().waitFor();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot run " + program.command(), e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted while " + program.command() + " ran", e);
    }
  }

  @Override
  public long start(Program program, Path output) {
    try {
      return builder(program)
          .redirectInput(Redirect.from(NOWHERE))
          .redirectOutput(output.toFile())
          .redirectError(Redirect.DISCARD)
          .start()
          .pid();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot start " + program.command(), e);
    }
  }

  private static ProcessBuilder builder(Program program) {
    ProcessBuilder builder =
        new ProcessBuilder(program.command()).directory(program.directory().toFile());
    builder.environment().putAll(program.environment());
    return builder;
  }

  private static Path temporary(String suffix) {
    try {
      return Files.createTempFile("hodos-loop", "." + suffix);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot create a file for a program's " + suffix, e);
    }
  }

  private static void remove(Path file) {
    try {
      Files.deleteIfExists(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot remove " + file, e);
    }
  }
}
