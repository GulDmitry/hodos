package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.finding.Mutant;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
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
}
