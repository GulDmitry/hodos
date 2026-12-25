package dev.hodos.loop.fake;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.ProcessBuilder.Redirect;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.stream.Stream;

// A repository holding the real scripts of loop/bin, a fake gradlew building the distribution and a
// fake java first on PATH;
// each fake writes its arguments to <name>.calls beside itself, java also the files of its class
// path's folder.
public final class TestLauncherBuilder {

  private final Path root;

  public TestLauncherBuilder(Path root) {
    this.root = root;
    script(
        root.resolve("gradlew"),
        """
        printf '%s\\n' "$*" >> "$0.calls"
        mkdir -p "$2/loop/build/install/hodos-loop/lib"
        : > "$2/loop/build/install/hodos-loop/lib/hodos-loop.jar"
        """);
    script(
        root.resolve("fake/java"),
        """
        printf '%s\\n' "$*" >> "$0.calls"
        ls "$(dirname "$3")" >> "$0.calls"
        """);
    for (String name : List.of("hodos-loop", "question-guard")) {
      copy(Path.of("bin", name), root.resolve("loop/bin").resolve(name));
    }
  }

  public TestLauncherBuilder distribution() {
    write(root.resolve("loop/build/install/hodos-loop/lib/hodos-loop.jar"), "");
    return this;
  }

  public TestLauncherBuilder state(String name, String text) {
    write(root.resolve("local/loop").resolve(name), text);
    return this;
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

  public Ran run(String script, String input, String... arguments) {
    ProcessBuilder builder =
        new ProcessBuilder(
                Stream.concat(
                        Stream.of(root.resolve("loop/bin").resolve(script).toString()),
                        Stream.of(arguments))
                    .toList())
            .directory(root.toFile())
            .redirectInput(Redirect.PIPE);
    builder.environment().put("PATH", root.resolve("fake") + ":" + System.getenv("PATH"));
    try {
      Process process = builder.start();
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
    try {
      Files.createDirectories(to.getParent());
      Files.copy(from, to, StandardCopyOption.COPY_ATTRIBUTES);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot copy " + from, e);
    }
  }

  private static void write(Path file, String text) {
    try {
      Files.createDirectories(file.getParent());
      Files.writeString(file, text, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }

  public record Ran(int exit, String out, String err) {}
}
