package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TestGeneratedTreeBuilderTest {

  @TempDir private Path first;
  @TempDir private Path second;

  @Test
  void whenOneSeedIsBuiltTwiceThenBothTreesAreEqualByteForByte() throws IOException {
    new TestGeneratedTreeBuilder(7, 5).write(first);
    new TestGeneratedTreeBuilder(7, 5).write(second);

    assertThat(TestTreeFiles.read(first)).hasSize(6).isEqualTo(TestTreeFiles.read(second));
  }

  @Test
  void whenTheSizeIsTenTimesLargerThenTheTreeHoldsTenTimesTheRequirementsAndStructureFindsNothing()
      throws IOException {
    new TestGeneratedTreeBuilder(7, 5).write(first);
    new TestGeneratedTreeBuilder(7, 50).write(second);
    StringWriter out = new StringWriter();
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .setErr(new PrintWriter(err))
            .execute("check", "structure", second.toString());

    assertThat(TestTreeFiles.requirements(second))
        .isEqualTo(10 * TestTreeFiles.requirements(first));
    assertThat(exit).isZero();
    assertThat(out.toString() + err).isEmpty();
  }
}
