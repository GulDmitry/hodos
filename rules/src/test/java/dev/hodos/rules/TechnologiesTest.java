package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class TechnologiesTest {

  private final Path root = Path.of(System.getProperty("hodos.root"));

  @Test
  void aCatalogVersionWithNoTechnologiesRowIsReportedNamingItsKey() throws IOException {
    String sources = Files.readString(root.resolve("docs/sources.md"));
    String technologies = sources.substring(sources.indexOf("\n## Technologies"));
    List<String> catalog = Files.readAllLines(root.resolve("gradle/libs.versions.toml"));
    int from = catalog.indexOf("[versions]");
    int to = catalog.indexOf("[libraries]");

    List<String> withoutRow =
        catalog.subList(from + 1, to).stream()
            .map(Pattern.compile("^([\\w-]+) = \"([^\"]+)\"")::matcher)
            .filter(Matcher::find)
            .filter(line -> !technologies.contains(line.group(2)))
            .map(line -> line.group(1) + " " + line.group(2))
            .toList();

    assertThat(withoutRow).isEmpty();
  }

  @Test
  void aToolAnInstallStepNamesWithNoTechnologiesRowIsReportedNamingIt() throws IOException {
    String sources = Files.readString(root.resolve("docs/sources.md"));
    List<String> rows = sources.substring(sources.indexOf("\n## Technologies")).lines().toList();

    List<String> withoutRow =
        new Workflows()
            .jobs().stream()
                .flatMap(job -> job.runs().stream())
                .flatMap(run ->
                    Pattern.compile("npm install --global (?:@[\\w.-]+/)?([\\w.-]+)@(\\S+)")
                        .matcher(run)
                        .results())
                .filter(install ->
                    rows.stream()
                        .noneMatch(row ->
                            row.toLowerCase(Locale.ROOT)
                                    .contains(install.group(1).toLowerCase(Locale.ROOT))
                                && row.contains(install.group(2))))
                .map(install -> install.group(1) + " " + install.group(2))
                .distinct()
                .toList();

    assertThat(withoutRow).isEmpty();
  }
}
