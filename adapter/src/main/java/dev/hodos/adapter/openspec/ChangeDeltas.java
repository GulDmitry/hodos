package dev.hodos.adapter.openspec;

import dev.hodos.adapter.profile.hook.Hook;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Plain;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class ChangeDeltas implements Hook {

  private static final Pattern DELTA = Pattern.compile("^(ADDED|MODIFIED|REMOVED) Requirements$");
  private static final String ADDED = "ADDED Requirements";
  private static final String REMOVED = "REMOVED Requirements";
  private static final String ARCHIVE = "archive";
  private static final String LAYER = "spec";
  private static final String REQUIREMENT = "Requirement:";
  private static final String RENAMED = "RENAMED Requirements";
  private static final int DELTA_DEPTH = 3;
  private static final int SECTION_LEVEL = 2;
  private static final int REQUIREMENT_LEVEL = 3;

  @Override
  public String name() {
    return "change-deltas";
  }

  @Override
  public Set<NodeKind> kinds() {
    return Set.of();
  }

  @Override
  public Fragment apply(DocumentTree tree, String role, List<Node> nodes) {
    List<Node> changed =
        nodes.stream()
            .map(node -> node.kind() == NodeKind.CHANGE ? change(tree, node) : node)
            .toList();
    return new Fragment(
        OpenSpecProfile.CHANGE.equals(role) && changed.isEmpty()
            ? Stream.concat(changed.stream(), Stream.of(proposal(tree))).toList()
            : changed,
        OpenSpecProfile.CHANGE_DELTA.equals(role) ? deltas(tree) : List.of(),
        List.of());
  }

  private static Node proposal(DocumentTree tree) {
    int last = tree.blocks().isEmpty() ? 1 : tree.blocks().getLast().span().lastLine();
    return new Node(
        OpenSpecProfile.change(OpenSpecProfile.folder(tree.file(), 1)),
        NodeKind.CHANGE,
        LAYER,
        new Span(tree.file(), 1, last),
        archived(tree.file(), new TreeMap<>()));
  }

  private static Node change(DocumentTree tree, Node node) {
    return new Node(
        OpenSpecProfile.change(OpenSpecProfile.folder(tree.file(), 1)),
        node.kind(),
        node.layer(),
        node.span(),
        archived(tree.file(), new TreeMap<>(node.fields())));
  }

  private static SortedMap<String, String> archived(String file, SortedMap<String, String> fields) {
    String holder = OpenSpecProfile.folder(file, 2);
    if (ARCHIVE.equals(holder.substring(holder.lastIndexOf('/') + 1))) {
      fields.put(Node.ARCHIVED, "true");
    }
    return fields;
  }

  private static List<Edge> deltas(DocumentTree tree) {
    String file = tree.file();
    CanonicalId change = OpenSpecProfile.change(OpenSpecProfile.folder(file, DELTA_DEPTH));
    String capability = OpenSpecProfile.folder(file, 1);
    capability = capability.substring(capability.lastIndexOf('/') + 1);
    List<Edge> edges = new ArrayList<>();
    String section = "";
    Optional<String> from = Optional.empty();
    for (Block block : tree.blocks()) {
      if (block instanceof Heading heading && heading.level() <= SECTION_LEVEL) {
        section = heading.level() == SECTION_LEVEL ? Plain.text(heading.inlines()) : "";
        from = Optional.empty();
      } else if (RENAMED.equals(section)) {
        Optional<Edge> renamed = Renames.edge(block, change, capability, from);
        Optional<String> pending = from;
        from = renamed.isPresent() ? Optional.empty() : Renames.from(block).or(() -> pending);
        renamed.ifPresent(edges::add);
      } else if (DELTA.matcher(section).matches()) {
        delta(block, change, capability, section).ifPresent(edges::add);
      }
    }
    return edges;
  }

  private static SortedMap<String, String> attributes(String section) {
    return switch (section) {
      case ADDED -> new TreeMap<>(Map.of(Edge.DECLARES, "true"));
      case REMOVED -> new TreeMap<>(Map.of(Edge.REMOVES, "true"));
      default -> new TreeMap<>();
    };
  }

  private static Optional<Edge> delta(
      Block block, CanonicalId change, String capability, String section) {
    if (block instanceof Heading heading && heading.level() == REQUIREMENT_LEVEL) {
      String text = Plain.text(heading.inlines());
      if (text.startsWith(REQUIREMENT)) {
        String title = text.substring(REQUIREMENT.length()).strip();
        return Optional.of(
            new Edge(
                change,
                EdgeKind.SPECIFIES,
                OpenSpecProfile.requirement(capability, title),
                heading.span(),
                text,
                title,
                true,
                attributes(section)));
      }
    }
    return Optional.empty();
  }
}
