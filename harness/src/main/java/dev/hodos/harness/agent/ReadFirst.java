package dev.hodos.harness.agent;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// The rows of AGENTS.md's "Read before you plan or change" table that a stream's paths point at.
// A path segment points at a row when a link of its read-first cell names that segment, a folder or
// a file without its extension; a segment named by three rows or more points at none.
final class ReadFirst {

  private static final String HEADING = "## Read before you plan or change";
  private static final Pattern LINK = Pattern.compile("\\]\\(([^)]+)\\)");
  private static final Pattern PATH = Pattern.compile("[A-Za-z0-9_.~-]+(?:/[A-Za-z0-9_.~-]+)+/?");
  private static final int GENERIC = 3;
  private static final int MIN_CELLS = 3;

  private final List<Row> rows;

  ReadFirst(Path agents) {
    rows = read(agents);
  }

  List<String> rowsFor(String streamBlock) {
    Set<String> wanted = new HashSet<>();
    Matcher paths = PATH.matcher(streamBlock);
    while (paths.find()) {
      for (String part : paths.group().split("/", -1)) {
        wanted.add(segment(part));
      }
    }
    List<String> matched = new ArrayList<>();
    for (Row row : rows) {
      boolean specific =
          row.segments().stream()
              .anyMatch(part ->
                  wanted.contains(part)
                      && rows.stream().filter(other -> other.segments().contains(part)).count()
                          < GENERIC);
      if (specific) {
        matched.add(row.text());
      }
    }
    return matched;
  }

  private static List<Row> read(Path agents) {
    List<String> lines;
    try {
      lines = Files.readAllLines(agents, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + agents, e);
    }
    List<Row> rows = new ArrayList<>();
    boolean inside = false;
    for (String line : lines) {
      if (line.startsWith("#")) {
        inside = HEADING.equals(line);
      } else if (inside) {
        rowOf(line).ifPresent(rows::add);
      }
    }
    return rows;
  }

  private static Optional<Row> rowOf(String line) {
    if (!line.startsWith("|") || line.matches("^\\|[-| ]+\\|$")) {
      return Optional.empty();
    }
    String[] cells = line.split("\\|", -1);
    return cells.length >= MIN_CELLS && cells[2].contains("](")
        ? Optional.of(new Row(line, segments(cells[2])))
        : Optional.empty();
  }

  private static Set<String> segments(String cell) {
    Set<String> parts = new HashSet<>();
    Matcher links = LINK.matcher(cell);
    while (links.find()) {
      String target = links.group(1).replaceFirst("#.*", "");
      for (String part : target.split("/", -1)) {
        if (!part.isEmpty() && !"..".equals(part)) {
          parts.add(segment(part));
        }
      }
    }
    return parts;
  }

  private static String segment(String part) {
    int dot = part.lastIndexOf('.');
    return (dot > 0 ? part.substring(0, dot) : part).toLowerCase(Locale.ROOT);
  }

  private record Row(String text, Set<String> segments) {}
}
