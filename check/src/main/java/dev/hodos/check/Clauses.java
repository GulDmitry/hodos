package dev.hodos.check;

import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.core.tree.FrontMatter;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Plain;
import dev.hodos.core.tree.Table;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class Clauses {

  private static final Pattern SENTENCE_END = Pattern.compile("(?<=[.!?])\\s+");
  private static final Pattern MARKS = Pattern.compile("[\\p{P}\\p{S}]+");
  private static final Pattern SPACE = Pattern.compile("\\s+");

  private Clauses() {}

  static SortedSet<String> of(DocumentTree document, Set<Integer> lines, Set<String> named) {
    return document.blocks().stream()
        .flatMap(block -> texts(block, lines, named))
        .flatMap(text -> Arrays.stream(SENTENCE_END.split(text)))
        .map(Clauses::normal)
        .filter(clause -> !clause.isEmpty())
        .collect(Collectors.toCollection(TreeSet::new));
  }

  static String normal(String text) {
    String unmarked = MARKS.matcher(text.toLowerCase(Locale.ROOT)).replaceAll(" ");
    return SPACE.matcher(unmarked).replaceAll(" ").strip();
  }

  private static Stream<String> texts(Block block, Set<Integer> lines, Set<String> named) {
    return switch (block) {
      case Passage passage ->
          Stream.of(passage)
              .filter(_ -> lines.contains(passage.span().firstLine()))
              .map(own -> Plain.text(own.inlines()));
      case ListItem item -> item.blocks().stream().flatMap(inner -> texts(inner, lines, named));
      case Table table ->
          Stream.concat(Stream.of(table.head()), table.rows().stream())
              .filter(row -> lines.contains(row.span().firstLine()))
              .map(row ->
                  row.cells().stream()
                      .map(cell -> Plain.text(cell.inlines()))
                      .filter(cell -> !named.contains(normal(cell)))
                      .collect(Collectors.joining(" ")));
      case Heading _, FencedBlock _, FrontMatter _ -> Stream.empty();
      case null -> Stream.empty();
    };
  }
}
