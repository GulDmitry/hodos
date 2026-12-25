package dev.hodos.harness.host;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HostProgramsTest {

  @TempDir private Path folder;

  @Test
  void whenOneProgramRunsPastItsLimitThenItIsStoppedAndTheResultSaysSo() {
    Outcome outcome =
        new HostPrograms()
            .run(new Program(List.of("sleep", "30"), folder, Map.of(), "", Duration.ofMillis(200)));

    assertThat(outcome.stopped()).isTrue();
  }

  @Test
  void whenOneProgramEndsWithinItsLimitThenItsExitAndOutputAreTheResult() {
    Outcome outcome =
        new HostPrograms()
            .run(new Program(List.of("cat"), folder, Map.of(), "abc", Duration.ofSeconds(30)));

    assertThat(outcome).isEqualTo(new Outcome(0, "abc", "", false));
  }
}
