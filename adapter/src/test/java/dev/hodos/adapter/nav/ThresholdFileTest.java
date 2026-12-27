package dev.hodos.adapter.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Metric;
import dev.hodos.core.nav.Threshold;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ThresholdFileTest {

  @TempDir private Path root;

  @Test
  void thresholdFileIsReadAsItsMetricRateAndChange() throws IOException {
    Files.writeString(root.resolve("orphan.yml"), "metric: recall\nrate: 0.2\nchange: -0.1\n");

    Threshold threshold = new ThresholdFile(root).read("orphan");

    assertThat(threshold).isEqualTo(new Threshold("orphan", Metric.RECALL, 0.2, -0.1));
  }

  @Test
  void aRateOfExactlyOneIsRead() throws IOException {
    Files.writeString(root.resolve("full.yml"), "metric: recall\nrate: 1\nchange: -0.1\n");

    assertThat(new ThresholdFile(root).read("full"))
        .isEqualTo(new Threshold("full", Metric.RECALL, 1.0, -0.1));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "'metric: speed\nrate: 0.1\nchange: -0.1\n' | the key `metric` names none of: recall,"
            + " precision, f1",
        "'metric: f1\nrate: 0\nchange: -0.1\n' | the key `rate` needs a share above 0, at most 1",
        "'metric: f1\nrate: 1.5\nchange: -0.1\n' | the key `rate` needs a share above 0, at most 1",
        "'metric: f1\nrate: 0.1\n' | names no `change`",
        "'metric: f1\nrate: 0.1\nchange: 0\n' | the key `change` needs a drop below 0"
      })
  void thresholdFileOfTheWrongShapeFailsNamingTheKey(String text, String reason)
      throws IOException {
    Files.writeString(root.resolve("orphan.yml"), text.replace("\\n", "\n"));

    assertThatThrownBy(() -> new ThresholdFile(root).read("orphan"))
        .isInstanceOf(CaseException.class)
        .hasMessageContaining(reason);
  }
}
