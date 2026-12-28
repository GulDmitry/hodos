package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.fuzz.TestFuzzFolderBuilder;
import dev.hodos.adapter.fuzz.TestMutatedTextBuilder;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.finding.Mutant;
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

class MutantFileTest {

  @TempDir private Path root;

  @Test
  void writtenMutantsAreReadBackInScenarioOrder() {
    MutantFile file = new MutantFile(root.resolve("hodos-proof/mutants.json"));

    file.write(
        List.of(
            new Mutant("cart#scenario:b", "#### Scenario: B", "--- a/B.java\n"),
            new Mutant("cart#scenario:a", "#### Scenario: A", "--- a/A.java\n")));

    assertThat(file.read())
        .extracting(Mutant::scenario)
        .containsExactly("cart#scenario:a", "cart#scenario:b");
  }

  @Test
  void absentFileHoldsNoMutant() {
    assertThat(new MutantFile(root.resolve("mutants.json")).read()).isEmpty();
  }

  @Test
  void entryLackingItsDiffIsRefusedNamingTheFile() throws IOException {
    Files.writeString(root.resolve("mutants.json"), "[{\"scenario\": \"a\", \"text\": \"t\"}]");

    assertThatThrownBy(() -> new MutantFile(root.resolve("mutants.json")).read())
        .isInstanceOf(ConfigurationException.class)
        .hasMessageContaining("mutants.json");
  }

  @Provide
  Arbitrary<byte[]> files() {
    return new TestMutatedTextBuilder(TestMutatedTextBuilder.STORED).bytes();
  }

  @Property(seed = "97")
  boolean whenStoredFileIsAnyBytesThenTheReaderGivesValueOrRefusal(@ForAll("files") byte[] bytes)
      throws IOException {
    try (TestFuzzFolderBuilder folder = new TestFuzzFolderBuilder()) {
      try {
        new MutantFile(folder.file("mutants.json", bytes)).read();
        return true;
      } catch (ConfigurationException _) {
        return true;
      }
    }
  }
}
