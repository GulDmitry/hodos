package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LabelFileTest {

  @TempDir private Path root;

  @Test
  void whenRowsLabelFindingsRightAndWrongThenEachPathAndLineHoldsItsVerdict() throws IOException {
    Path file = root.resolve("labels.tsv");
    Files.writeString(file, "path\tline\tlabel\na.md\t3\tright\nb.md\t7\twrong\n\n");

    assertThat(new LabelFile(file).read()).isEqualTo(Map.of("a.md:3", true, "b.md:7", false));
  }

  @Test
  void whenLabelIsNeitherRightNorWrongThenTheReadFailsNamingTheLine() throws IOException {
    Path file = root.resolve("labels.tsv");
    Files.writeString(file, "path\tline\tlabel\na.md\t3\tmaybe\n");

    assertThatThrownBy(() -> new LabelFile(file).read())
        .isInstanceOf(ConfigurationException.class)
        .hasMessageContaining("labels.tsv:2");
  }

  @Test
  void whenOneFindingIsLabelledTwiceThenTheReadFailsNamingTheLine() throws IOException {
    Path file = root.resolve("labels.tsv");
    Files.writeString(file, "path\tline\tlabel\na.md\t3\tright\na.md\t3\twrong\n");

    assertThatThrownBy(() -> new LabelFile(file).read())
        .isInstanceOf(ConfigurationException.class)
        .hasMessageContaining("labels.tsv:3")
        .hasMessageContaining("labelled twice");
  }

  @Test
  void whenTheHeaderIsMissingThenTheReadFails() throws IOException {
    Path file = root.resolve("labels.tsv");
    Files.writeString(file, "a.md\t3\tright\n");

    assertThatThrownBy(() -> new LabelFile(file).read())
        .isInstanceOf(ConfigurationException.class)
        .hasMessageContaining("first line");
  }
}
