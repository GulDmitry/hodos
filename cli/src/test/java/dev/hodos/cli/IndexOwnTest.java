package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class IndexOwnTest {

  @TempDir private Path root;

  @Test
  void whenATreeIsIndexedAndRebuiltThenTheTwoFoldersAreTheSameAndTheRunExitsZero()
      throws IOException {
    new TestGeneratedTreeBuilder(5, 6).write(root);
    ByteArrayOutputStream err = new ByteArrayOutputStream();

    int exit =
        IndexOwn.run(
            new String[] {"index", "--no-cache", root.toString()},
            new PrintStream(err, true, StandardCharsets.UTF_8));

    assertThat(exit).isZero();
    assertThat(err.toString(StandardCharsets.UTF_8)).isEmpty();
  }

  @Test
  void whenTheTreeIsNoDirectoryThenTheFirstRunsExitIsTheRunsExit() throws IOException {
    int exit =
        IndexOwn.run(
            new String[] {"index", root.resolve("none").toString()},
            new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));

    assertThat(exit).isNotZero();
  }
}
