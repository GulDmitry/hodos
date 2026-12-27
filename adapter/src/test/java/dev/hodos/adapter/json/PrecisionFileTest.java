package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.fuzz.TestFuzzFolderBuilder;
import dev.hodos.adapter.fuzz.TestMutatedTextBuilder;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.finding.Precision;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PrecisionFileTest {

  @TempDir private Path root;

  @Test
  void storedRecallAndPrecisionAreReadPerModelAndPromptVersion() throws IOException {
    Files.writeString(
        root.resolve("hodos-model-check.json"),
        """
        {"checks": [
          {"model": "m", "prompt": "1", "recall": 0.8, "precision": 0.62},
          {"model": "n", "prompt": "2", "recall": 0.7, "precision": 0.95}]}
        """);

    assertThat(new PrecisionFile(root).read())
        .containsExactly(new Precision("m", "1", 0.8, 0.62), new Precision("n", "2", 0.7, 0.95));
  }

  @Test
  void recallOfZeroAndPrecisionOfOneAreRead() throws IOException {
    Files.writeString(
        root.resolve("hodos-model-check.json"),
        """
        {"checks": [{"model": "m", "prompt": "1", "recall": 0, "precision": 1}]}
        """);

    assertThat(new PrecisionFile(root).read()).containsExactly(new Precision("m", "1", 0.0, 1.0));
  }

  @Test
  void treeWithoutStoredPrecisionReadsAsEmpty() {
    assertThat(new PrecisionFile(root).read()).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{\"checks\": [",
        "{}",
        "{\"checks\": [{\"model\": \"m\", \"recall\": 0.8, \"precision\": 0.6}]}",
        "{\"checks\": [{\"model\": \"m\", \"prompt\": \"1\", \"recall\": 0.8, \"precision\": 1.2}]}"
      })
  void storedPrecisionLackingFieldOrOutsideZeroToOneIsRefusedNamingTheFile(String text)
      throws IOException {
    Files.writeString(root.resolve("hodos-model-check.json"), text);

    assertThatThrownBy(() -> new PrecisionFile(root).read())
        .isInstanceOf(ConfigurationException.class)
        .hasMessageStartingWith(root.resolve("hodos-model-check.json") + ": ");
  }

  @Provide
  Arbitrary<byte[]> files() {
    return new TestMutatedTextBuilder(TestMutatedTextBuilder.STORED).bytes();
  }

  @Property(seed = "97")
  boolean whenStoredFileIsAnyBytesThenTheReaderGivesValueOrRefusal(@ForAll("files") byte[] bytes)
      throws IOException {
    try (TestFuzzFolderBuilder folder = new TestFuzzFolderBuilder()) {
      folder.file("hodos-model-check.json", bytes);
      try {
        new PrecisionFile(folder.root()).read();
        return true;
      } catch (ConfigurationException _) {
        return true;
      }
    }
  }
}
