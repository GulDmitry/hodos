package dev.hodos.rules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

final class MeasurementSections {

  private final Path root;

  MeasurementSections(Path root) {
    this.root = root;
  }

  List<Section> all() {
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

  static List<String> lines(Path page) {
    try {
      return Files.readAllLines(page);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + page, e);
    }
  }

  static String read(Path page) {
    return String.join("\n", lines(page));
  }

  record Section(String page, String heading, String body) {}
}
