package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class MeasurementStandTest {

  private static final Pattern STAND_LINK = Pattern.compile("stand/measurements/([\\w.-]+)/");

  @Test
  void aSectionThatRunsNavBenchLinksAnExistingStandFolder() throws IOException {
    Path root = Path.of(System.getProperty("hodos.root")).toAbsolutePath().normalize();
    List<String> lines = Files.readAllLines(root.resolve("docs/measurements.md"));
    List<String> navSections = new ArrayList<>();
    List<String> unlinked = new ArrayList<>();
    for (int start = 0; start < lines.size(); start++) {
      if (!lines.get(start).startsWith("## ")) {
        continue;
      }
      int end = start + 1;
      while (end < lines.size() && !lines.get(end).startsWith("## ")) {
        end++;
      }
      String section = String.join("\n", lines.subList(start, end));
      if (section.contains("nav bench")) {
        navSections.add(lines.get(start));
        boolean linked = false;
        Matcher link = STAND_LINK.matcher(section);
        while (link.find()) {
          linked |= Files.isDirectory(root.resolve("stand/measurements").resolve(link.group(1)));
        }
        if (!linked) {
          unlinked.add(lines.get(start));
        }
      }
      start = end - 1;
    }
    assertThat(navSections).as("sections that run nav bench").isNotEmpty();
    assertThat(unlinked).as("nav bench sections with no existing stand folder").isEmpty();
  }
}
