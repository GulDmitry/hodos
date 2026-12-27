package dev.hodos.nav;

import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Effort;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Outcome;
import dev.hodos.core.nav.Ran;
import dev.hodos.core.nav.Score;
import dev.hodos.core.nav.Transcript;
import dev.hodos.core.port.Usage;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public final class TestRanBuilder {

  private Arm arm = Arm.FLAT;
  private String id = "abc-1";
  private boolean control;
  private Accuracy accuracy = new Accuracy(0, 0, 0, false);
  private int tokensRead;
  private String corpus = "one";
  private Usage usage = new Usage(0, 0);

  public TestRanBuilder arm(Arm value) {
    arm = value;
    return this;
  }

  public TestRanBuilder gold(String caseId, Accuracy value) {
    id = caseId;
    control = false;
    accuracy = value;
    return this;
  }

  public TestRanBuilder control(String caseId, Accuracy value) {
    id = caseId;
    control = true;
    accuracy = value;
    return this;
  }

  public TestRanBuilder tokensRead(int value) {
    tokensRead = value;
    return this;
  }

  public TestRanBuilder corpus(String value) {
    corpus = value;
    return this;
  }

  public TestRanBuilder usage(int input, int output) {
    usage = new Usage(input, output);
    return this;
  }

  public Ran build() {
    return new Ran(
        corpus,
        1,
        new TestCaseBuilder().id(id).build(),
        new Transcript(
            id,
            arm,
            Optional.empty(),
            0,
            List.of(),
            0,
            new Outcome(Ending.ANSWERED, List.of(), Optional.empty()),
            usage),
        new Score(
            id,
            control,
            Ending.ANSWERED,
            accuracy,
            new Effort(tokensRead, OptionalInt.empty(), 0, 0, 0, false)),
        0);
  }
}
