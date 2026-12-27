package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.fuzz.TestFuzzFolderBuilder;
import dev.hodos.adapter.fuzz.TestMutatedTextBuilder;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.finding.FrozenFinding;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BaselineFileTest {

  @TempDir private Path root;

  @Test
  void treeWithoutBaselineReadsAsEmpty() {
    assertThat(new BaselineFile(root).read()).isEmpty();
  }

  @Test
  void findingsAreWrittenSortedAndReadBack() throws IOException {
    BaselineFile baseline = new BaselineFile(root);

    baseline.write(
        List.of(
            new FrozenFinding("size", "b.md", "page `b.md` holds 9 lines"),
            new FrozenFinding("links", "a.md", "link `x.md` reaches no file")));

    assertThat(baseline.read())
        .containsExactly(
            new FrozenFinding("links", "a.md", "link `x.md` reaches no file"),
            new FrozenFinding("size", "b.md", "page `b.md` holds 9 lines"));
    assertThat(Files.readString(root.resolve("hodos-baseline.json")))
        .startsWith("{\n  \"findings\" : [ {\n    \"gate\" : \"links\",")
        .endsWith("} ]\n}\n");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{\"findings\": [",
        "{}",
        "{\"findings\": [{\"gate\": \"links\", \"message\": \"x\"}]}"
      })
  void baselineThatIsNoJsonOrLacksFieldFailsNamingTheFile(String text) throws IOException {
    Files.writeString(root.resolve("hodos-baseline.json"), text);

    assertThatThrownBy(() -> new BaselineFile(root).read())
        .isInstanceOf(ConfigurationException.class)
        .hasMessageStartingWith(root.resolve("hodos-baseline.json") + ": ");
  }

  @Provide
  Arbitrary<byte[]> files() {
    return new TestMutatedTextBuilder(TestMutatedTextBuilder.STORED).bytes();
  }

  @Property(seed = "97")
  boolean whenStoredFileIsAnyBytesThenTheReaderGivesValueOrRefusal(@ForAll("files") byte[] bytes)
      throws IOException {
    try (TestFuzzFolderBuilder folder = new TestFuzzFolderBuilder()) {
      folder.file("hodos-baseline.json", bytes);
      try {
        new BaselineFile(folder.root()).read();
        return true;
      } catch (ConfigurationException _) {
        return true;
      }
    }
  }
}
