package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.cli.compose.Gates;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.InstantSource;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class HodosCommandTest {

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
  void everyTopLevelCommandHasItsFeatureRowNamingIt() throws IOException {
    List<String> rows =
        Files.readString(root.resolve("docs/features.md"))
            .lines()
            .filter(line -> line.startsWith("| ") && !line.startsWith("| feature"))
            .toList();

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
  void rootHelpListsTheVersionOption() {
    assertThat(new TestRunBuilder().run("--help").out()).contains("--version");
  }

  @Test
  void noArgumentPrintsTheRootHelpOnStandardOutputAndExitsZero() {
    StringWriter out = new StringWriter();

    int exit = Hodos.commandLine().setOut(new PrintWriter(out)).execute();

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualTo(new TestRunBuilder().run("--help").out());
  }

  @Test
  void helpCommandPrintsWhatTheCommandHelpOptionPrints() {
    assertThat(new TestRunBuilder().run("help", "check").out())
        .isEqualTo(new TestRunBuilder().run("check", "--help").out());
  }

  @Test
  void checkSynopsisShowsTheDirectoryOptional() {
    assertThat(new TestRunBuilder().run("check", "--help").out()).contains("[<directory>]");
  }

  @Test
  void whenColourIsAlwaysThenAnOptionNameInTheHelpCarriesOneStyleEscape() {
    String help = new TestRunBuilder().run("--color", "always", "--help").out();

    assertThat(help).containsPattern("\u001b\\[(?:1|3\\d|4\\d)[;m][^\\n]*--color");
  }

  @Test
  void whenColourIsNeverThenTheHelpHoldsNoEscape() {
    assertThat(new TestRunBuilder().run("--color", "never", "--help").out())
        .doesNotContain("\u001b");
  }
}
