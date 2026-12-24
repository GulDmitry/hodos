package dev.hodos.nav;

import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Effort;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Outcome;
import dev.hodos.core.nav.Ran;
import dev.hodos.core.nav.Score;
import dev.hodos.core.nav.Transcript;
import dev.hodos.core.nav.Usage;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

final class TestRanBuilder {

  private Arm arm = Arm.FLAT;
  private String id = "abc-1";
  private boolean control;
  private Accuracy accuracy = new Accuracy(0, 0, 0, false);
  private int tokensRead;

  TestRanBuilder arm(Arm value) {
    arm = value;
    return this;
  }

  TestRanBuilder gold(String caseId, Accuracy value) {
    id = caseId;
    control = false;
    accuracy = value;
    return this;
  }

  TestRanBuilder control(String caseId, Accuracy value) {
    id = caseId;
    control = true;
    accuracy = value;
    return this;
  }

  TestRanBuilder tokensRead(int value) {
    tokensRead = value;
    return this;
  }

  Ran build() {
    return new Ran(
        "one",
        1,
        new TestCaseBuilder().id(id).build(),
        new Transcript(
            id,
            arm,
            0,
            List.of(),
            0,
            new Outcome(Ending.ANSWERED, List.of(), Optional.empty()),
            new Usage(0, 0)),
        new Score(
            id,
            control,
            Ending.ANSWERED,
            accuracy,
            new Effort(tokensRead, OptionalInt.empty(), 0, 0)),
        0);
  }
}
