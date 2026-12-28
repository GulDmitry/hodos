package dev.hodos.advise;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

final class IdPrefix {

  private static final Pattern NUMBERED = Pattern.compile("([A-Za-z]+)-?\\d+");

  private IdPrefix() {}

  static Optional<String> of(Node node) {
    String local = node.id().local().orElse("");
    Matcher numbered = NUMBERED.matcher(local.substring(local.lastIndexOf(':') + 1));
    return node.kind() != NodeKind.DOCUMENT && numbered.matches()
        ? Optional.of(numbered.group(1))
        : Optional.empty();
  }

  static SortedMap<String, List<Node>> grouped(List<Node> nodes) {
    Map<String, List<Node>> grouped =
        nodes.stream()
            .filter(node -> of(node).isPresent())
            .sorted(Comparator.comparing(Node::id))
            .collect(Collectors.groupingBy(node -> of(node).orElseThrow()));
    return new TreeMap<>(grouped);
  }
}
