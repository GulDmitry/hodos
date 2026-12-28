package dev.hodos.adapter.openspec;

import dev.hodos.adapter.profile.hook.Hook;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.StoreFolders;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Plain;
import java.util.List;
import java.util.Optional;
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
    Optional<List<Block>> purpose =
        tree.blocks().stream().anyMatch(CapabilityPurpose::purpose)
            ? Optional.of(
                tree.blocks().stream()
                    .dropWhile(block -> !purpose(block))
                    .skip(1)
                    .takeWhile(block -> !(block instanceof Heading))
                    .toList())
            : Optional.empty();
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

  private static Node purposed(Node capability, Optional<List<Block>> purpose) {
    SortedMap<String, String> fields = new TreeMap<>(capability.fields());
    purpose.ifPresent(blocks ->
        fields.put(
            "purpose",
            blocks.stream()
                .filter(Passage.class::isInstance)
                .map(passage -> Plain.text(((Passage) passage).inlines()))
                .collect(Collectors.joining("\n"))));
    String folder = OpenSpecProfile.folder(capability.span().file(), 1);
    String name = folder.substring(folder.lastIndexOf('/') + 1);
    return new Node(
        CanonicalId.namespaced(StoreFolders.holding(folder).orElse(name), "capability", name),
        capability.kind(),
        capability.layer(),
        capability.span(),
        fields);
  }
}
