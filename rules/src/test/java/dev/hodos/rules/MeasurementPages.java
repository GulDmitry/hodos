package dev.hodos.rules;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

final class MeasurementPages {

  private static final Pattern DATED = Pattern.compile("## (\\d{4}-\\d{2}-\\d{2}) (\\S.*)");
  private static final Pattern STAND_LINK = Pattern.compile("stand/measurements/([\\w.-]+)/");
  private static final Pattern INDEX_ROW = Pattern.compile("\\| (\\d{4}-\\d{2}-\\d{2}) \\|.*");

  private static final Pattern PIN = Pattern.compile("([\\w-]+): \\{commit: [0-9a-f]{40}\\}");
  private static final Pattern COMMIT =
      Pattern.compile(
          "\\b(?=[0-9a-f]*\\d)[0-9a-f]{7,40}\\b|stand/corpora\\.yml|sources\\.md#corpora");

  private final Path root = Path.of(System.getProperty("hodos.root")).toAbsolutePath().normalize();
  private final MeasurementSections measurements = new MeasurementSections(root);

  List<String> headingsNotDatedWithTitle() {
    return measurements.all().stream()
        .map(MeasurementSections.Section::heading)
        .filter(heading -> !DATED.matcher(heading).matches())
        .toList();
  }

  List<String> navSections() {
    return measurements.all().stream()
        .filter(section -> section.body().contains("nav bench"))
        .map(MeasurementSections.Section::heading)
        .toList();
  }

  List<String> navSectionsLinkingNoStandFolder() {
    return measurements.all().stream()
        .filter(section -> section.body().contains("nav bench"))
        .filter(section -> !linksStandFolder(section.body()))
        .map(MeasurementSections.Section::heading)
        .toList();
  }

  List<String> sectionsNamingAPublicCorpusWithoutItsCommit() {
    List<Pattern> corpora =
        pinnedCorpora().stream()
            .map(name -> Pattern.compile("\\b" + Pattern.quote(name) + "\\b"))
            .toList();
    return measurements.all().stream()
        .filter(section -> corpora.stream().anyMatch(name -> name.matcher(section.body()).find()))
        .filter(section -> !COMMIT.matcher(section.body()).find())
        .map(section -> section.page() + ": " + section.heading())
        .toList();
  }

  private List<String> pinnedCorpora() {
    return MeasurementSections.lines(root.resolve("stand/corpora.yml")).stream()
        .map(PIN::matcher)
        .filter(Matcher::matches)
        .map(pin -> pin.group(1))
        .toList();
  }

  List<String> sectionsDatedAfterTheOneAboveThem() {
    List<MeasurementSections.Section> all = measurements.all();
    return IntStream.range(1, all.size())
        .filter(each -> all.get(each).page().equals(all.get(each - 1).page()))
        .filter(
            each -> date(all.get(each).heading()).compareTo(date(all.get(each - 1).heading())) > 0)
        .mapToObj(each -> all.get(each).page() + ": " + all.get(each).heading())
        .toList();
  }

  List<String> sectionsWithNoRowInTheIndex() {
    String index = MeasurementSections.read(root.resolve("docs/measurements.md"));
    return measurements.all().stream()
        .map(MeasurementSections.Section::heading)
        .filter(heading -> !index.contains(DATED.matcher(heading).replaceFirst("$2")))
        .toList();
  }

  List<String> indexRowsDatedAfterTheOneAboveThem() {
    List<String> dates =
        Files.isRegularFile(root.resolve("docs/measurements.md"))
            ? MeasurementSections.lines(root.resolve("docs/measurements.md")).stream()
                .map(INDEX_ROW::matcher)
                .filter(Matcher::matches)
                .map(row -> row.group(1))
                .toList()
            : List.of();
    return IntStream.range(1, dates.size())
        .filter(each -> dates.get(each).compareTo(dates.get(each - 1)) > 0)
        .mapToObj(each -> "row " + (each + 1) + ": " + dates.get(each))
        .toList();
  }

  private boolean linksStandFolder(String body) {
    return STAND_LINK
        .matcher(body)
        .results()
        .anyMatch(
            link -> Files.isDirectory(root.resolve("stand/measurements").resolve(link.group(1))));
  }

  private static String date(String heading) {
    Matcher dated = DATED.matcher(heading);
    return dated.matches() ? dated.group(1) : "";
  }
}
