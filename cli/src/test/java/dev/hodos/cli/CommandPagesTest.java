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

class CommandPagesTest {

  private final Path root = Path.of(System.getProperty("hodos.root"));
  private final CommandLine hodos =
      Hodos.commandLine(Map.of(), false, InstantSource.fixed(Instant.EPOCH));

  @Test
  void everyTopLevelCommandHasOneReadmeRow() throws IOException {
    String readme = Files.readString(root.resolve("README.md"));
    List<String> commands =
        hodos.getSubcommands().keySet().stream().filter(name -> !"help".equals(name)).toList();

    assertThat(commands).isNotEmpty();
    assertThat(commands)
        .allSatisfy(command ->
            assertThat(
                    readme
                        .lines()
                        .filter(
                            Pattern.compile(
                                    "^\\| [A-Za-z]+ \\| `" + Pattern.quote(command) + "` \\|.*")
                                .asMatchPredicate()))
                .as("README row of %s", command)
                .hasSize(1));
  }

  @Test
  void everyTopLevelCommandHasExactlyOneUsageHeading() throws IOException {
    String usage = Files.readString(root.resolve("docs/usage.md"));
    List<String> commands =
        hodos.getSubcommands().keySet().stream().filter(name -> !"help".equals(name)).toList();

    assertThat(commands)
        .allSatisfy(command ->
            assertThat(
                    usage
                        .lines()
                        .filter(
                            Pattern.compile("^## .*`hodos " + Pattern.quote(command) + "[ `].*")
                                .asMatchPredicate()))
                .as("usage heading of %s", command)
                .hasSize(1));
  }

  @Test
  void everySecondLevelCommandBesideTheGatesHasItsUsageLine() throws IOException {
    String usage = Files.readString(root.resolve("docs/usage.md"));
    List<String> commands =
        hodos.getSubcommands().entrySet().stream()
            .filter(top -> !"help".equals(top.getKey()))
            .flatMap(top ->
                top.getValue().getSubcommands().keySet().stream()
                    .filter(name ->
                        !"check".equals(top.getKey()) || !Gates.descriptions().containsKey(name))
                    .map(name -> top.getKey() + " " + name))
            .toList();

    assertThat(commands).isNotEmpty();
    assertThat(commands)
        .allSatisfy(command ->
            assertThat(
                    usage
                        .lines()
                        .filter(
                            Pattern.compile(
                                    "^(\\$ )?`?hodos " + Pattern.quote(command) + "(?![\\w-]).*")
                                .asMatchPredicate()))
                .as("usage line of %s", command)
                .isNotEmpty());
  }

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
}
