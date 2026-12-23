package dev.hodos.adapter.profile.select;

import dev.hodos.core.graph.Node;
import dev.hodos.core.profile.Column;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.tree.FrontMatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public final class FrontMatterSelect implements Select {

  private static final String ID = "id";

  @Override
  public Stream<Node> nodes(NodeRule rule, List<Placed> placed) {
    String key =
        rule.id().column().stream()
            .filter(Column.Header.class::isInstance)
            .map(column -> ((Column.Header) column).text())
            .findFirst()
            .orElse(ID);
    return placed.stream()
        .filter(each -> each.block() instanceof FrontMatter)
        .map(each -> node(rule, key, (FrontMatter) each.block()))
        .flatMap(Optional::stream);
  }

  private static Optional<Node> node(NodeRule rule, String key, FrontMatter front) {
    Map<String, String> fields = new HashMap<>();
    front.fields().forEach((name, values) -> fields.put(name, String.join(", ", values)));
    return Nodes.identified(rule, front.span(), fields.getOrDefault(key, ""), fields);
  }
}
