package dev.hodos.harness.host;

import dev.hodos.harness.port.Program;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

// A real git repository on `release` holding a passing gradlew; branch(..) adds a worktree on a new
// branch with one commit, as a build agent leaves it.
public final class TestGitRepoBuilder {

  private final Path root;

  public TestGitRepoBuilder(Path root) {
    this.root = root;
    git(root, "init", "-q", "-b", "release");
    git(root, "config", "user.name", "acme");
    git(root, "config", "user.email", "acme@example.org");
    write(root.resolve("gradlew"), "#!/bin/sh\nexit 0\n");
    root.resolve("gradlew").toFile().setExecutable(true);
    write(root.resolve(".gitignore"), "local/\n.claude/\n");
    git(root, "add", "gradlew", ".gitignore");
    git(root, "commit", "-q", "-m", "start");
  }

  public TestGitRepoBuilder gradlew(String script) {
    write(root.resolve("gradlew"), script);
    git(root, "add", "gradlew");
    git(root, "commit", "-q", "-m", "gradlew");
    return this;
  }

  public TestGitRepoBuilder onRelease(String file, String text, String subject) {
    write(root.resolve(file), text);
    git(root, "add", file);
    git(root, "commit", "-q", "-m", subject);
    return this;
  }

  public TestGitRepoBuilder branch(String name, String file, String text, String subject) {
    Path tree = root.resolve(".claude/worktrees").resolve(name);
    git(root, "worktree", "add", "-q", "-b", name, tree.toString(), "release");
    write(tree.resolve(file), text);
    git(tree, "add", file);
    git(tree, "commit", "-q", "-m", subject);
    return this;
  }

  public TestGitRepoBuilder ignored(String branch, String file, String text) {
    write(root.resolve(".claude/worktrees").resolve(branch).resolve(file), text);
    return this;
  }

  public TestGitRepoBuilder stage(String file, String text) {
    write(root.resolve(file), text);
    git(root, "add", file);
    return this;
  }

  public TestGitRepoBuilder track(String file, String text, String subject) {
    return onRelease(file, text, subject);
  }

  public String git(String... arguments) {
    return git(root, arguments);
  }

  private static String git(Path folder, String... arguments) {
    List<String> command = Stream.concat(Stream.of("git"), Stream.of(arguments)).toList();
    return new HostPrograms()
        .run(new Program(command, folder, Map.of(), "", Duration.ofSeconds(60)))
        .output()
        .strip();
  }

  private static void write(Path file, String text) {
    try {
      Files.createDirectories(file.getParent());
      Files.writeString(file, text);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }
}
