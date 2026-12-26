package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.index.GeneratedSummary;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SummariesFileTest {

  @TempDir private Path root;

  @Test
  void storedSummaryIsReadWithItsSourceHash() throws IOException {
    Files.createDirectories(root.resolve(".hodos"));
    Files.writeString(
        root.resolve(".hodos/summaries.json"),
        "[{\"id\": \"check#requirement:links\", \"hash\": \"h1\", \"text\": \"check: A link"
            + " resolves.\", \"queries\": [\"zebra\"], \"model\": \"haiku\"}]");

    assertThat(new SummariesFile(root, ".hodos/summaries.json").read())
        .containsExactly(
            new GeneratedSummary(
                "check#requirement:links",
                "h1",
                "check: A link resolves.",
                List.of("zebra"),
                "haiku"));
  }

  @Test
  void noSummariesFileReadsAsNoGeneratedSummary() {
    assertThat(new SummariesFile(root, ".hodos/summaries.json").read()).isEmpty();
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"id\": 1} | holds no list of generated summaries",
        "[{\"id\": \"a\", \"hash\": \"h\", \"text\": \"A.\", \"queries\": [],"
            + " \"model\": \"m\"}, {\"id\": \"a\", \"hash\": \"h\","
            + " \"text\": \"B.\", \"queries\": [], \"model\": \"m\"}] | holds `a` twice",
        "[{\"id\": \"a\", \"hash\": \"h\", \"text\": \"A.\\nB.\", \"queries\": [],"
            + " \"model\": \"m\"}] | holds a summary of `a` over"
            + " more than one line"
      })
  void summariesFileNoFlatIndexCanServeFailsNamingWhy(String stored, String reason)
      throws IOException {
    Files.createDirectories(root.resolve(".hodos"));
    Files.writeString(root.resolve(".hodos/summaries.json"), stored);

    assertThatThrownBy(() -> new SummariesFile(root, ".hodos/summaries.json").read())
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(root.resolve(".hodos/summaries.json") + " " + reason);
  }

  @Test
  void writtenSummariesAreReadBackSortedAndTwiceWrittenAreEqualBytes() throws IOException {
    GeneratedSummary b = new GeneratedSummary("b#requirement:b", "h2", "b: B.", List.of("q"), "m");
    GeneratedSummary a = new GeneratedSummary("a#requirement:a", "h1", "a: A.", List.of(), "m");
    SummariesFile file = new SummariesFile(root, "kept/summaries.json");
    file.write(List.of(a, b));
    byte[] first = Files.readAllBytes(root.resolve("kept/summaries.json"));

    file.write(file.read());

    assertThat(file.read()).containsExactly(a, b);
    assertThat(Files.readAllBytes(root.resolve("kept/summaries.json"))).isEqualTo(first);
  }
}
