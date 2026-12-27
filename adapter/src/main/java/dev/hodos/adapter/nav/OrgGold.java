package dev.hodos.adapter.nav;

import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.OrgRow;
import dev.hodos.core.nav.RowClass;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class OrgGold {

  public static final String HEADER = "id\tclass\tfacts";

  private static final int COLUMNS = 3;

  public List<OrgRow> read(Path file) {
    List<String> lines;
    try {
      lines = Files.readAllLines(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the gold " + file, e);
    }
    if (lines.isEmpty() || !HEADER.equals(lines.getFirst())) {
      throw new CaseException(file + ": the first line is not the header `" + HEADER + "`");
    }
    return rows(file, lines);
  }

  private static List<OrgRow> rows(Path file, List<String> lines) {
    List<OrgRow> rows = new ArrayList<>();
    Set<String> held = new HashSet<>();
    for (int line = 1; line < lines.size(); line++) {
      if (!lines.get(line).isBlank()) {
        OrgRow row = row(file, line + 1, List.of(lines.get(line).split("\t", -1)));
        if (!held.add(row.id())) {
          throw new CaseException(file + ": line " + (line + 1) + " repeats the id");
        }
        rows.add(row);
      }
    }
    return List.copyOf(rows);
  }

  private static OrgRow row(Path file, int line, List<String> cells) {
    if (cells.size() != COLUMNS) {
      throw new CaseException(
          file + ": line " + line + " holds " + cells.size() + " columns, not " + COLUMNS);
    }
    RowClass rowClass =
        Arrays.stream(RowClass.values())
            .filter(each -> each.label().equals(cells.get(1).toLowerCase(Locale.ROOT)))
            .findFirst()
            .orElseThrow(() ->
                new CaseException(
                    file + ": line " + line + ": `class` is none of as-is, to-be, intent"));
    return new OrgRow(
        cells.getFirst(),
        rowClass,
        Arrays.stream(cells.get(2).split(","))
            .map(String::strip)
            .filter(name -> !name.isEmpty())
            .collect(Collectors.toSet()));
  }
}
