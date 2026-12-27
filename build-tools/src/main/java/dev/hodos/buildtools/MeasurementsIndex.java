package dev.hodos.buildtools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class MeasurementsIndex {

  private static final Pattern SECTION = Pattern.compile("^## (\\d{4}-\\d{2}-\\d{2}) (.+)$");
  private static final String HEADER = "| date | what was measured | page |";

  private final Path pages;

  MeasurementsIndex(Path pages) {
    this.pages = pages;
  }

  public static void main(String[] args) throws IOException {
    MeasurementsIndex index = new MeasurementsIndex(Path.of(args[0]));
    Path committed = Path.of(args[1]);
    if (args.length > 2 && "--write".equals(args[2])) {
      Files.writeString(committed, index.replaced(Files.readString(committed)));
      return;
    }
    List<String> findings = index.check(Files.readString(committed));
    if (!findings.isEmpty()) {
      throw new IllegalStateException(
          committed + " differs from its topic pages:\n  " + String.join("\n  ", findings));
    }
  }

  List<String> rows() {
    record Row(String date, String page, int position, String text) {}

    List<Row> rows = new ArrayList<>();
    try (Stream<Path> files = Files.list(pages)) {
      for (Path file : files.filter(f -> f.toString().endsWith(".md")).sorted().toList()) {
        String page = file.getFileName().toString().replaceFirst("\\.md$", "");
        boolean fenced = false;
        int position = 0;
        for (String line : Files.readAllLines(file)) {
          fenced ^= line.startsWith("```");
          Matcher section = SECTION.matcher(line);
          if (!fenced && section.matches()) {
            String title = section.group(2);
            String link = "measurements/" + page + ".md";
            rows.add(
                new Row(
                    section.group(1),
                    page,
                    position++,
                    "| %s | [%s](%s#%s) | [%s](%s) |"
                        .formatted(
                            section.group(1), title, link, anchor(line.substring(3)), page, link)));
          }
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the topic pages in " + pages, e);
    }
    return rows.stream()
        .sorted(
            Comparator.comparing(Row::date)
                .reversed()
                .thenComparing(Row::page)
                .thenComparingInt(Row::position))
        .map(Row::text)
        .toList();
  }

  List<String> check(String committed) {
    List<String> rendered = rows();
    List<String> held = tableRows(committed);
    List<String> findings = new ArrayList<>();
    rendered.stream()
        .filter(row -> !held.contains(row))
        .map(row -> "missing row " + row)
        .forEach(findings::add);
    held.stream()
        .filter(row -> !rendered.contains(row))
        .map(row -> "stale row " + row)
        .forEach(findings::add);
    if (findings.isEmpty() && !rendered.equals(held)) {
      findings.add("rows are not newest first");
    }
    return List.copyOf(findings);
  }

  String replaced(String committed) {
    List<String> lines = new ArrayList<>(committed.lines().toList());
    int start = lines.indexOf(HEADER);
    int end = start + 2;
    while (end < lines.size() && lines.get(end).startsWith("|")) {
      end++;
    }
    List<String> table = new ArrayList<>(lines.subList(start, start + 2));
    table.addAll(rows());
    lines.subList(start, end).clear();
    lines.addAll(start, table);
    return String.join("\n", lines) + "\n";
  }

  private static List<String> tableRows(String committed) {
    return committed
        .lines()
        .dropWhile(line -> !line.equals(HEADER))
        .skip(2)
        .takeWhile(line -> line.startsWith("|"))
        .toList();
  }

  private static String anchor(String heading) {
    return heading.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N} _-]", "").replace(' ', '-');
  }
}
