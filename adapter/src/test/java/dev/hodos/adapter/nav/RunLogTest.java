package dev.hodos.adapter.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.Effort;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Origin;
import dev.hodos.core.nav.Outcome;
import dev.hodos.core.nav.Ran;
import dev.hodos.core.nav.Score;
import dev.hodos.core.nav.Transcript;
import dev.hodos.core.port.Usage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RunLogTest {

  @TempDir private Path root;

  @Test
  void runIsLoggedWithItsSecondsTokensAndCost() throws IOException {
    RunLog log =
        new RunLog(
            root.resolve("stand/runs.log"),
            new Spending(
                OptionalDouble.of(3),
                OptionalDouble.of(15),
                OptionalDouble.empty(),
                OptionalDouble.empty()));

    log.append(
        new Ran(
            "one",
            2,
            new Case(
                "abc-1",
                "Which rule?",
                List.of(),
                CaseClass.CONTROL,
                Optional.empty(),
                Optional.of("none"),
                new Origin(Optional.empty(), Optional.empty(), true)),
            new Transcript(
                "abc-1",
                Arm.FLAT,
                Optional.empty(),
                0,
                List.of(),
                0,
                new Outcome(Ending.HOP_LIMIT, List.of(), Optional.empty()),
                new Usage(1000, 100, 2000, 5000)),
            new Score(
                "abc-1",
                true,
                Ending.HOP_LIMIT,
                new Accuracy(0, 0, 0, false),
                new Effort(0, OptionalInt.empty(), 0, 0, 0, false)),
            7));

    assertThat(Files.readAllLines(root.resolve("stand/runs.log")))
        .containsExactly(
            "one\tabc-1\tflat\tseed 2\thop limit\t7 s\t1000 in\t100 out\t0.0255"
                + "\t2000 cache-written\t5000 cache-read");
  }
}
