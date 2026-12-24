package dev.hodos.adapter.profile.suggest;

import dev.hodos.adapter.markdown.DocumentTreeBuilder;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Header;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Plain;
import dev.hodos.core.tree.Table;
import java.util.Collections;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public record Counts(SortedMap<String, Integer> roles, SortedMap<String, Integer> nodes) {

  static final String PAGE = "page";

  private static final Pattern ROLE = Pattern.compile("^<!--\\s*([A-Za-z][\\w-]*)");
  private static final Pattern ID = Pattern.compile("^([A-Za-z]+)([-_.]?)\\d+$");
  private static final Pattern NUMBERED = Pattern.compile("^\\d+(?:\\.\\d+)*\\.?\\s+\\S");
  private static final String SECTION = "^(?P<id>\\d+(?:\\.\\d+)*)\\.?\\s+(?P<title>.+)$";

  public Counts {
    roles = Collections.unmodifiableSortedMap(new TreeMap<>(roles));
    nodes = Collections.unmodifiableSortedMap(new TreeMap<>(nodes));
  }

  public static Counts of(SortedMap<String, String> files) {
    DocumentTreeBuilder builder = new DocumentTreeBuilder();
    SortedMap<String, Integer> roles = new TreeMap<>();
    SortedMap<String, Integer> nodes = new TreeMap<>();
    files.forEach((path, text) -> {
      DocumentTree tree = builder.read(path, text);
      String role = tree.header().map(Header::text).flatMap(Counts::role).orElse(PAGE);
      roles.merge(role, 1, Integer::sum);
      tree.blocks().stream()
          .flatMap(block -> rules(block, role))
          .forEach(rule -> nodes.merge(rule, 1, Integer::sum));
    });
    return new Counts(roles, nodes);
  }

  private static Optional<String> role(String header) {
    Matcher matcher = ROLE.matcher(header);
    return matcher.find() ? Optional.of(matcher.group(1)) : Optional.empty();
  }

  private static Stream<String> rules(Block block, String role) {
    return switch (block) {
      case Table table -> rows(table, role);
      case Heading heading ->
          Stream.of(Plain.text(heading.inlines()).strip())
              .filter(title -> NUMBERED.matcher(title).find())
              .map(_ ->
                  "{ kind: section, in: %s, select: heading, levels: [%d], pattern: '%s' }"
                      .formatted(role, heading.level(), SECTION));
      case null, default -> Stream.empty();
    };
  }

  private static Stream<String> rows(Table table, String role) {
    String column =
        Optional.of(first(table.head().cells().stream()))
            .filter(header -> !header.isEmpty())
            .map(header -> "['" + header.replace("'", "''") + "', 1]")
            .orElse("1");
    return table.rows().stream()
        .map(row -> ID.matcher(first(row.cells().stream())))
        .filter(Matcher::matches)
        .map(id ->
            ("{ kind: requirement, in: %s, select: table-row,"
                    + " id: { column: %s, pattern: '^%s%s\\d+$' } }")
                .formatted(role, column, id.group(1), id.group(2).replace(".", "\\.")));
  }

  private static String first(Stream<Cell> cells) {
    return cells.findFirst().map(cell -> Plain.text(cell.inlines()).strip()).orElse("");
  }
}
