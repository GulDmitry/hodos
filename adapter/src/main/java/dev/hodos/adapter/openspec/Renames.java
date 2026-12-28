package dev.hodos.adapter.openspec;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Plain;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Renames {

  private static final Pattern FROM = Pattern.compile("^FROM:\\s*#{3}\\s*Requirement:(.+)$");
  private static final Pattern TO = Pattern.compile("^TO:\\s*#{3}\\s*Requirement:(.+)$");

  private Renames() {}

  static Optional<Edge> edge(
      Block block, CanonicalId change, String capability, Optional<String> from) {
    return from.flatMap(
        old -> rename(block, TO).map(title -> renaming(block, change, capability, old, title)));
  }

  private static Edge renaming(
      Block block, CanonicalId change, String capability, String old, String title) {
    return new Edge(
        change,
        EdgeKind.SPECIFIES,
        OpenSpecProfile.requirement(capability, title),
        span(block),
        text(block),
        title,
        true,
        new TreeMap<>(
            Map.of(Edge.RENAMED_FROM, OpenSpecProfile.requirement(capability, old).value())));
  }

  static Optional<String> from(Block block) {
    return rename(block, FROM);
  }

  private static Optional<String> rename(Block block, Pattern side) {
    Matcher matcher = side.matcher(text(block));
    return matcher.matches() ? Optional.of(matcher.group(1).strip()) : Optional.empty();
  }

  private static String text(Block block) {
    return switch (block) {
      case Passage passage -> Plain.text(passage.inlines());
      case ListItem item -> item.blocks().stream().map(Renames::text).findFirst().orElse("");
      case null, default -> "";
    };
  }

  private static Span span(Block block) {
    return switch (block) {
      case Passage passage -> passage.span();
      case ListItem item -> item.span();
      case null, default -> new Span("", 1, 1);
    };
  }
}
