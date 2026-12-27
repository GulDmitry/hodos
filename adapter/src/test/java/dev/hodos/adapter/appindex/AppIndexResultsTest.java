package dev.hodos.adapter.appindex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.TaskRun;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AppIndexResultsTest {

  @TempDir private Path root;

  @Test
  void resultsRowIsReadAsItsCaseArmSeedOutcomeTokensAndSteps() throws IOException {
    Path file = root.resolve("results.tsv");
    Files.writeString(
        file,
        """
        case\tarm\tseed\tpassed\ttokens\tsteps
        abc-1\tstock\t2\ttrue\t1200\t7

        abc-2\tapp-index\t3\tfalse\t900\t4
        """);

    assertThat(new AppIndexResults().read(file))
        .containsExactly(
            new TaskRun("abc-1", "stock", 2, true, 1200, 7),
            new TaskRun("abc-2", "app-index", 3, false, 900, 4));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "'case\tarm\tseed\n' | the first line is not the header",
        "'case\tarm\tseed\tpassed\ttokens\tsteps\nabc-1\tstock\t1\ttrue\t9\n' | line 2 holds 5"
            + " columns, not 6",
        "'case\tarm\tseed\tpassed\ttokens\tsteps\nabc-1\tstock\t1\tyes\t9\t1\n' | `passed` is"
            + " neither true nor false",
        "'case\tarm\tseed\tpassed\ttokens\tsteps\nabc-1\tstock\tone\ttrue\t9\t1\n' | `seed` is no"
            + " whole number at or above 0",
        "'case\tarm\tseed\tpassed\ttokens\tsteps\nabc-1\tstock\t1\ttrue\t-9\t1\n' | `tokens` is no"
            + " whole number at or above 0"
      })
  void resultsOfTheWrongShapeFailNamingTheLineAndColumn(String text, String reason)
      throws IOException {
    Path file = root.resolve("results.tsv");
    Files.writeString(file, text.replace("\\t", "\t").replace("\\n", "\n"));

    assertThatThrownBy(() -> new AppIndexResults().read(file))
        .isInstanceOf(CaseException.class)
        .hasMessageContaining(reason);
  }

  @Test
  void rowWithZeroSeedTokensAndStepsIsRead() throws IOException {
    Path file = root.resolve("results.tsv");
    Files.writeString(
        file, "case\tarm\tseed\tpassed\ttokens\tsteps\nabc-1\tstock\t0\tfalse\t0\t0\n");

    assertThat(new AppIndexResults().read(file))
        .containsExactly(new TaskRun("abc-1", "stock", 0, false, 0, 0));
  }
}
