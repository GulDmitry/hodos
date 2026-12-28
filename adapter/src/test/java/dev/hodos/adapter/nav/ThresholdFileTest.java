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

  @ParameterizedTest
  @CsvSource({"mrr,MRR", "recall-at-10,RECALL_AT_10"})
  void thresholdFileNamingRankedMetricIsRead(String key, Metric metric) throws IOException {
    Files.writeString(root.resolve("orphan.yml"), "metric: " + key + "\nrate: 0.1\nchange: -0.1\n");

    assertThat(new ThresholdFile(root).read("orphan").metric()).isEqualTo(metric);
  }

  @Test
  void defectClassesAreTheThresholdFilesOfTheFolderInNameOrderAndNoSubfolder() throws IOException {
    Files.writeString(root.resolve("orphan.yml"), "");
    Files.writeString(root.resolve("depth.yml"), "");
    Files.writeString(root.resolve("notes.txt"), "");
    Files.createDirectories(root.resolve("advise"));

    assertThat(new ThresholdFile(root).defects()).containsExactly("depth", "orphan");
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
            + " precision, f1, mrr, recall-at-10",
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

  @Test
  void adviceKindsAreThresholdFilesUnderAdviseExpectingRise() throws IOException {
    Files.createDirectories(root.resolve("advise"));
    Files.writeString(
        root.resolve("advise/split-node.yml"), "metric: mrr\nrate: 0.1\nchange: 0.03\n");

    ThresholdFile files = new ThresholdFile(root);

    assertThat(files.advice()).containsExactly("split-node");
    assertThat(files.readAdvice("split-node"))
        .isEqualTo(new Threshold("split-node", Metric.MRR, 0.1, 0.03));
  }

  @ParameterizedTest
  @CsvSource({"-0.03", "0"})
  void adviceThresholdNamingNoRiseFailsNamingRise(String change) throws IOException {
    Files.createDirectories(root.resolve("advise"));
    Files.writeString(
        root.resolve("advise/split-node.yml"), "metric: mrr\nrate: 0.1\nchange: " + change + "\n");

    assertThatThrownBy(() -> new ThresholdFile(root).readAdvice("split-node"))
        .isInstanceOf(CaseException.class)
        .hasMessageContaining("the key `change` needs a rise above 0");
  }

  @Test
  void rootWithNoAdviseFolderHasNoAdviceKindsAndNamesTheKindWhoseFileIsMissing() {
    assertThat(new ThresholdFile(root).advice()).isEmpty();
    assertThatThrownBy(() -> new ThresholdFile(root).readAdvice("split-node"))
        .isInstanceOf(CaseException.class)
        .hasMessageContaining("for the advice kind `split-node`; write it first");
  }

  @Test
  void modelRunReadsTheModelFolderBeforeTheClassFile() throws IOException {
    Files.createDirectories(root.resolve("model"));
    Files.writeString(root.resolve("vague-word.yml"), "metric: mrr\nrate: 0.2\nchange: -0.05\n");
    Files.writeString(
        root.resolve("model/vague-word.yml"), "metric: recall\nrate: 0.2\nchange: -0.05\n");
    Files.writeString(root.resolve("orphan.yml"), "metric: recall\nrate: 0.2\nchange: -0.1\n");

    ThresholdFile files = new ThresholdFile(root);

    assertThat(files.readModel("vague-word").metric()).isEqualTo(Metric.RECALL);
    assertThat(files.read("vague-word").metric()).isEqualTo(Metric.MRR);
    assertThat(files.readModel("orphan").metric()).isEqualTo(Metric.RECALL);
    assertThat(files.defects()).containsExactly("orphan", "vague-word");
  }
}
