package dev.hodos.rules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final class MeasurementPages {

  private static final Pattern DATED = Pattern.compile("## (\\d{4}-\\d{2}-\\d{2}) (\\S.*)");
  private static final Pattern STAND_LINK = Pattern.compile("stand/measurements/([\\w.-]+)/");
  private static final Pattern INDEX_ROW = Pattern.compile("\\| (\\d{4}-\\d{2}-\\d{2}) \\|.*");

  private final Path root = Path.of(System.getProperty("hodos.root")).toAbsolutePath().normalize();

  List<String> headingsNotDatedWithTitle() {
    return sections().stream()
        .map(Section::heading)
        .filter(heading -> !DATED.matcher(heading).matches())
        .toList();
  }

  List<String> navSections() {
    return sections().stream()
        .filter(section -> section.body().contains("nav bench"))
        .map(Section::heading)
        .toList();
  }

  List<String> navSectionsLinkingNoStandFolder() {
    return sections().stream()
        .filter(section -> section.body().contains("nav bench"))
        .filter(section -> !linksStandFolder(section.body()))
        .map(Section::heading)
        .toList();
  }

  List<String> sectionsDatedAfterTheOneAboveThem() {
    List<Section> all = sections();
    return IntStream.range(1, all.size())
        .filter(each -> all.get(each).page().equals(all.get(each - 1).page()))
        .filter(
            each -> date(all.get(each).heading()).compareTo(date(all.get(each - 1).heading())) > 0)
        .mapToObj(each -> all.get(each).page() + ": " + all.get(each).heading())
        .toList();
  }

  List<String> sectionsWithNoRowInTheIndex() {
    String index = read(root.resolve("docs/measurements.md"));
    return sections().stream()
        .map(Section::heading)
        .filter(heading -> !index.contains(DATED.matcher(heading).replaceFirst("$2")))
        .toList();
  }

  List<String> indexRowsDatedAfterTheOneAboveThem() {
    List<String> dates =
        Files.isRegularFile(root.resolve("docs/measurements.md"))
            ? lines(root.resolve("docs/measurements.md")).stream()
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

  private List<Section> sections() {
    List<Section> sections = new ArrayList<>();
    for (Path page : pages()) {
      String name = page.getFileName().toString();
      String heading = null;
      List<String> body = new ArrayList<>();
      for (String line : lines(page)) {
        if (line.startsWith("## ")) {
          if (heading != null) {
            sections.add(new Section(name, heading, String.join("\n", body)));
          }
          heading = line;
          body = new ArrayList<>();
        } else {
          body.add(line);
        }
      }
      if (heading != null) {
        sections.add(new Section(name, heading, String.join("\n", body)));
      }
    }
    return sections;
  }

  private List<Path> pages() {
    Path folder = root.resolve("docs/measurements");
    try (Stream<Path> pages = Files.list(folder)) {
      return pages.filter(page -> page.toString().endsWith(".md")).sorted().toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + folder, e);
    }
  }

  private static List<String> lines(Path page) {
    try {
      return Files.readAllLines(page);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + page, e);
    }
  }

  private static String read(Path page) {
    return String.join("\n", lines(page));
  }

  private record Section(String page, String heading, String body) {}
}
