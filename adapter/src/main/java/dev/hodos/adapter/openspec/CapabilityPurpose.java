package dev.hodos.adapter.openspec;

import dev.hodos.adapter.profile.Hook;
import dev.hodos.adapter.profile.Plain;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Passage;
import java.util.List;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class CapabilityPurpose implements Hook {

  private static final int PURPOSE_LEVEL = 2;

  @Override
  public String name() {
    return "capability-purpose";
  }

  @Override
  public Set<NodeKind> kinds() {
    return Set.of();
  }

  @Override
  public Fragment apply(DocumentTree tree, String role, List<Node> nodes) {
    if (tree.blocks().stream().noneMatch(CapabilityPurpose::purpose)) {
      return new Fragment(nodes, List.of(), List.of());
    }
    List<Block> purpose =
        tree.blocks().stream()
            .dropWhile(block -> !purpose(block))
            .skip(1)
            .takeWhile(block -> !(block instanceof Heading))
            .toList();
    return new Fragment(
        nodes.stream()
            .map(node -> node.kind() == NodeKind.CAPABILITY ? purposed(node, purpose) : node)
            .toList(),
        List.of(),
        List.of());
  }

  private static boolean purpose(Block block) {
    return block instanceof Heading heading
        && heading.level() == PURPOSE_LEVEL
        && "Purpose".equals(Plain.text(heading.inlines()));
  }

  private static Node purposed(Node capability, List<Block> purpose) {
    SortedMap<String, String> fields = new TreeMap<>(capability.fields());
    fields.put(
        "purpose",
        purpose.stream()
            .filter(Passage.class::isInstance)
            .map(passage -> Plain.text(((Passage) passage).inlines()))
            .collect(Collectors.joining("\n")));
    return new Node(
        capability.id(), capability.kind(), capability.layer(), capability.span(), fields);
  }
}
