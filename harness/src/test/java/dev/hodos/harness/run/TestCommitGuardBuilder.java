package dev.hodos.harness.run;

import dev.hodos.harness.host.HostPrograms;
import dev.hodos.harness.host.TestGitRepoBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

// A git repository holding a copy of `harness/bin/commit-guard` and the leak term `zebra`; run(..)
// feeds the hook the JSON of a Bash command in that repository.
public final class TestCommitGuardBuilder {

  private final Path root;
  private final TestGitRepoBuilder git;

  public TestCommitGuardBuilder(Path root) {
    this.root = root;
    this.git = new TestGitRepoBuilder(root);
    try {
      Path script = Files.createDirectories(root.resolve("harness/bin")).resolve("commit-guard");
      Files.copy(Path.of("bin/commit-guard"), script);
      script.toFile().setExecutable(true);
      Files.writeString(root.resolve("leak-terms.local.txt"), "# terms\nzebra\n");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot set up the guard in " + root, e);
    }
  }

  public TestCommitGuardBuilder track(String file, String text) {
    git.track(file, text, "add " + file);
    return this;
  }

  public TestCommitGuardBuilder stage(String file, String text) {
    git.stage(file, text);
    return this;
  }

  public TestCommitGuardBuilder edit(String file, String text) {
    try {
      Files.writeString(root.resolve(file), text);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
    return this;
  }

  public Outcome run(String command) {
    String json =
        "{\"tool_input\":{\"command\":\"%s\"},\"cwd\":\"%s\"}"
            .formatted(escaped(command), escaped(root.toString()));
    return new HostPrograms()
        .run(
            new Program(
                List.of(root.resolve("harness/bin/commit-guard").toString()),
                root,
                Map.of(),
                json,
                Duration.ofSeconds(30)));
  }

  private static String escaped(String text) {
    return text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
  }
}
