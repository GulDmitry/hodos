package dev.hodos.harness.launch;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MayLaunchVerbTest {

  @TempDir private Path repository;

  @ParameterizedTest
  @CsvSource({"10000, 0", "120000, 2"})
  void whenOneNewAgentWouldNotFitTheSessionsContextThenExit2(long grown, int exit) {
    assertThat(
            new MayLaunchVerb(
                    new TestLoopBuilder(repository).agents("agent-1").load(grown, 0).build())
                .call())
        .isEqualTo(exit);
  }
}
