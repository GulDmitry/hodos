package dev.hodos.cli.compose;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class GatesTest {

  private final Path root = Path.of(System.getProperty("hodos.root"));

  @Test
  void everyGateHasOneUsageRow() throws IOException {
    String usage = Files.readString(root.resolve("docs/usage.md"));

    assertThat(Gates.descriptions().keySet())
        .allSatisfy(gate ->
            assertThat(
                    usage
                        .lines()
                        .filter(
                            Pattern.compile("^\\| `" + Pattern.quote(gate) + "` \\|.*")
                                .asMatchPredicate()))
                .as("usage row of gate %s", gate)
                .hasSize(1));
  }

  @Test
  void everyGateHasItsFeatureRowNamingIt() throws IOException {
    List<String> rows =
        Files.readString(root.resolve("docs/features.md"))
            .lines()
            .filter(line -> line.startsWith("| ") && !line.startsWith("| feature"))
            .toList();

    assertThat(Gates.descriptions().keySet())
        .isNotEmpty()
        .allSatisfy(gate ->
            assertThat(rows)
                .as("feature row of gate %s", gate)
                .anyMatch(row -> row.contains("`" + gate + "`")));
  }
}
