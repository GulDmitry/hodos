package dev.hodos.harness.launch;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.seam.ContextLoad;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LaunchAllowanceTest {

  @ParameterizedTest
  @CsvSource({
    "50000,  2, 0, 10, BALANCED, true",
    "52000,  2, 0, 10, BALANCED, false",
    "52000,  2, 0, 10, TURBO,    true",
    "0,      2, 1,  3, BALANCED, false"
  })
  void whenOneNewAgentWouldNotFitTheSessionsContextOrOneSlotThenItIsRefused(
      long grown, int running, int spawned, int slots, Pace pace, boolean allowed) {
    assertThat(
            new LaunchAllowance()
                .refusal(new ContextLoad(grown, running), spawned, slots, pace)
                .isEmpty())
        .isEqualTo(allowed);
  }

  @Test
  void whenOneLaunchIsRefusedThenTheLineNamesTheCountsAndTheLimit() {
    assertThat(new LaunchAllowance().refusal(new ContextLoad(52_000, 2), 1, 10, Pace.BALANCED))
        .contains(
            "hodos-loop --may-launch: refused, grown=52000 running=2 spawned=1 r=33000 L=150000:"
                + " let the running agents return, then hand off.");
  }

  @ParameterizedTest
  @CsvSource({"10, 2, 3, 5", "3, 2, 4, 0"})
  void whenSlotsAreCountedThenTheFreeOnesAreTheRestNeverBelowZero(
      int slots, int running, int spawned, int free) {
    assertThat(new LaunchAllowance().free(new ContextLoad(0, running), spawned, slots))
        .isEqualTo(free);
  }
}
