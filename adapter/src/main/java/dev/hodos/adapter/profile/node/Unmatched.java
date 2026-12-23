package dev.hodos.adapter.profile.node;

import dev.hodos.adapter.profile.text.Groups;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Span;
import dev.hodos.core.profile.IgnoreRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Plain;
import dev.hodos.core.tree.Table;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class Unmatched {

  private static final String CODE = "unmatched-structure";

  private final List<IgnoreRule> ignores;

  Unmatched(Profile profile) {
    ignores = profile.ignores();
  }

  List<Diagnostic> diagnostics(DocumentTree tree, String role, List<Built> built) {
    return tree.blocks().stream().flatMap(block -> unmatched(block, role, built)).toList();
  }

  private Stream<Diagnostic> unmatched(Block block, String role, List<Built> built) {
    return switch (block) {
      case Heading heading when !claimed(heading, built) ->
          reported(role, IgnoreRule::heading, Plain.text(heading.inlines()), heading.span());
      case Table table when !claimed(table, built) ->
          reported(
              role,
              IgnoreRule::table,
              table.head().cells().stream()
                  .map(cell -> Plain.text(cell.inlines()))
                  .collect(Collectors.joining(" | ")),
              table.span());
      case ListItem item -> item.blocks().stream().flatMap(each -> unmatched(each, role, built));
      case null, default -> Stream.empty();
    };
  }

  private static boolean claimed(Heading heading, List<Built> built) {
    return built.stream()
        .anyMatch(each -> each.node().span().firstLine() == heading.span().firstLine());
  }

  private static boolean claimed(Table table, List<Built> built) {
    Set<Integer> rows =
        table.rows().stream().map(row -> row.span().lastLine()).collect(Collectors.toSet());
    return built.stream()
        .filter(each -> List.of("table-row", "field-table").contains(each.rule().select().kind()))
        .anyMatch(each -> rows.contains(each.node().span().lastLine()));
  }

  private Stream<Diagnostic> reported(
      String role, Function<IgnoreRule, Optional<String>> pattern, String subject, Span span) {
    boolean ignored =
        ignores.stream()
            .filter(ignore -> ignore.in().map(role::equals).orElse(true))
            .map(pattern)
            .flatMap(Optional::stream)
            .anyMatch(written -> Groups.of(Optional.of(written), subject).isPresent());
    return ignored
        ? Stream.empty()
        : Stream.of(
            new Diagnostic(
                CODE, subject, List.of(new Span(span.file(), span.firstLine(), span.firstLine()))));
  }
}
