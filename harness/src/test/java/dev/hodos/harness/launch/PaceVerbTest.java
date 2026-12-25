package dev.hodos.harness.launch;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.verb.Loop;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

class PaceVerbTest {

  @TempDir private Path repository;

  @ParameterizedTest
  @ValueSource(strings = {"balanced", "turbo"})
  void whenPaceGetsBalancedOrTurboThenItIsKeptAndPrinted(String pace) {
    TestLoopBuilder builder = new TestLoopBuilder(repository);
    Loop loop = builder.build();

    int exit = new CommandLine(new PaceVerb(loop)).execute(pace);

    assertThat(exit).isZero();
    assertThat(builder.terminal()).isEqualTo(pace + "\n");
    assertThat(loop.context().state().read("pace")).contains(pace);
  }

  @Test
  void whenPaceGetsAnotherWordThenExit2AndThePaceStays() {
    TestLoopBuilder builder = new TestLoopBuilder(repository);
    Loop loop = builder.build();

    int exit = new CommandLine(new PaceVerb(loop)).execute("slow");

    assertThat(exit).isEqualTo(2);
    assertThat(builder.terminal())
        .isEqualTo("hodos-loop --pace: 'slow' is not balanced or turbo\n");
    assertThat(loop.context().state().read("pace")).isEmpty();
  }
}
