package dev.hodos.harness.fake;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.ProcessBuilder.Redirect;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Stream;

// A repository holding the real scripts of harness/bin, a fake gradlew building the distribution
// and a
// fake java first on PATH;
// each fake writes its arguments to <name>.calls beside itself, java also the files of its class
// path's folder, then exits with the next line of java.exits.
public final class TestLauncherBuilder {

  // Linux refuses to execute a file (ETXTBSY) while a process forking in another test thread still
  // holds
  // its write descriptor, so no script is written while any process is being started.
  private static final ReentrantLock FORKS = new ReentrantLock();

  private final Path root;

  public TestLauncherBuilder(Path root) {
    this.root = root;
    script(
        root.resolve("gradlew"),
        """
        printf '%s\\n' "$*" >> "$0.calls"
        mkdir -p "$2/harness/build/install/hodos-loop/lib"
        : > "$2/harness/build/install/hodos-loop/lib/hodos-loop.jar"
        """);
    script(
        root.resolve("fake/java"),
        """
        printf '%s\\n' "$*" >> "$0.calls"
        ls "$(dirname "$3")" >> "$0.calls"
        [ -s "$0.exits" ] || exit 0
        code=$(head -n 1 "$0.exits")
        tail -n +2 "$0.exits" > "$0.exits.next"
        mv "$0.exits.next" "$0.exits"
        exit "$code"
        """);
    for (String name :
        List.of("hodos-loop", "question-guard", "commit-guard", "model-route-guard")) {
      copy(Path.of("bin", name), root.resolve("harness/bin").resolve(name));
    }
  }

  // The built distribution; each changed source, under the harness's sources, a minute newer.
  public TestLauncherBuilder distribution(String... changedSources) {
    write(root.resolve("harness/build/install/hodos-loop/lib/hodos-loop.jar"), "");
    Path built = root.resolve("harness/build/hodos-loop.built");
    write(built, "");
    for (String path : changedSources) {
      Path file = root.resolve("harness/src/main").resolve(path);
      write(file, "");
      try {
        Files.setLastModifiedTime(
            file, FileTime.fromMillis(Files.getLastModifiedTime(built).toMillis() + 60_000));
      } catch (IOException e) {
        throw new UncheckedIOException("Cannot date " + file, e);
      }
    }
    return this;
  }

  // The exit of each java call in turn; a call past them exits 0.
  public TestLauncherBuilder javaExits(String exits) {
    write(root.resolve("fake/java.exits"), exits);
    return this;
  }

  public TestLauncherBuilder state(String name, String text) {
    write(root.resolve("local/loop").resolve(name), text);
    return this;
  }

  public String hookInput(String command) {
    return "{\"cwd\":\"%s\",\"tool_input\":{\"command\":\"%s\"}}"
        .formatted(root, command.replace("\"", "\\\""));
  }

  public Path root() {
    return root;
  }

  public String calls(String fake) {
    Path file = root.resolve(fake + ".calls");
    try {
      return Files.isRegularFile(file) ? Files.readString(file, StandardCharsets.UTF_8) : "";
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  // The interrupt flag is restored: the one way to honour a thread's interruption.
  @SuppressWarnings("PMD.DoNotUseThreads")
  public Ran run(String script, String input, String... arguments) {
    ProcessBuilder builder =
        new ProcessBuilder(
                Stream.concat(
                        Stream.of(root.resolve("harness/bin").resolve(script).toString()),
                        Stream.of(arguments))
                    .toList())
            .directory(root.toFile())
            .redirectInput(Redirect.PIPE);
    builder.environment().put("PATH", root.resolve("fake") + ":" + System.getenv("PATH"));
    Process process;
    FORKS.lock();
    try {
      process = builder.start();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot run " + script, e);
    } finally {
      FORKS.unlock();
    }
    try {
      process.getOutputStream().write(input.getBytes(StandardCharsets.UTF_8));
      process.getOutputStream().close();
      String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
      String err = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
      return new Ran(process.waitFor(), out, err);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot run " + script, e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted while " + script + " ran", e);
    }
  }

  private static void script(Path file, String body) {
    write(file, "#!/bin/sh\n" + body);
    try {
      Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rwxr-xr-x"));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot make " + file + " executable", e);
    }
  }

  private static void copy(Path from, Path to) {
    FORKS.lock();
    try {
      Files.createDirectories(to.getParent());
      Files.copy(from, to, StandardCopyOption.COPY_ATTRIBUTES);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot copy " + from, e);
    } finally {
      FORKS.unlock();
    }
  }

  private static void write(Path file, String text) {
    FORKS.lock();
    try {
      Files.createDirectories(file.getParent());
      Files.writeString(file, text, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    } finally {
      FORKS.unlock();
    }
  }

  public record Ran(int exit, String out, String err) {}
}
