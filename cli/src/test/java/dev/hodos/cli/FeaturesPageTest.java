package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.InstantSource;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class FeaturesPageTest {

  private final List<String> rows;

  FeaturesPageTest() throws IOException {
    rows =
        Files.readString(Path.of(System.getProperty("hodos.root")).resolve("docs/features.md"))
            .lines()
            .filter(line -> line.startsWith("| ") && !line.startsWith("| feature"))
            .toList();
  }

  @Test
  void everyTopLevelCommandHasItsFeatureRowNamingIt() {
    CommandLine hodos = Hodos.commandLine(Map.of(), false, InstantSource.fixed(Instant.EPOCH));

    assertThat(hodos.getSubcommands().keySet().stream().filter(name -> !"help".equals(name)))
        .isNotEmpty()
        .allSatisfy(command ->
            assertThat(rows)
                .as("feature row of hodos %s", command)
                .anyMatch(
                    Pattern.compile(".*`hodos " + Pattern.quote(command) + "[ `].*")
                        .asMatchPredicate()));
  }

  @Test
  void everyGateHasItsFeatureRowNamingIt() {
    assertThat(Gates.descriptions().keySet())
        .isNotEmpty()
        .allSatisfy(gate ->
            assertThat(rows)
                .as("feature row of gate %s", gate)
                .anyMatch(row -> row.contains("`" + gate + "`")));
  }
}
