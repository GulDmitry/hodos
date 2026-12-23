package dev.hodos.adapter.openspec;

import dev.hodos.adapter.profile.Hook;
import dev.hodos.adapter.profile.Plain;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public final class ChangeDeltas implements Hook {

  private static final Pattern DELTA =
      Pattern.compile("^(ADDED|MODIFIED|REMOVED|RENAMED) Requirements$");
  private static final String REQUIREMENT = "Requirement:";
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
    return new Fragment(
        nodes.stream()
            .map(node -> node.kind() == NodeKind.CHANGE ? change(tree, node) : node)
            .toList(),
        OpenSpecProfile.CHANGE_DELTA.equals(role) ? deltas(tree) : List.of(),
        List.of());
  }

  private static Node change(DocumentTree tree, Node node) {
    return new Node(
        OpenSpecProfile.change(OpenSpecProfile.folder(tree.file(), 1)),
        node.kind(),
        node.layer(),
        node.span(),
        node.fields());
  }

  private static List<Edge> deltas(DocumentTree tree) {
    String file = tree.file();
    CanonicalId change = OpenSpecProfile.change(OpenSpecProfile.folder(file, DELTA_DEPTH));
    String capability = OpenSpecProfile.folder(file, 1);
    capability = capability.substring(capability.lastIndexOf('/') + 1);
    List<Edge> edges = new ArrayList<>();
    boolean inDelta = false;
    for (Block block : tree.blocks()) {
      if (block instanceof Heading heading) {
        String text = Plain.text(heading.inlines());
        if (heading.level() <= SECTION_LEVEL) {
          inDelta = heading.level() == SECTION_LEVEL && DELTA.matcher(text).matches();
        } else if (inDelta
            && heading.level() == REQUIREMENT_LEVEL
            && text.startsWith(REQUIREMENT)) {
          String title = text.substring(REQUIREMENT.length()).strip();
          edges.add(
              new Edge(
                  change,
                  EdgeKind.SPECIFIES,
                  OpenSpecProfile.requirement(capability, title),
                  heading.span(),
                  text,
                  title));
        }
      }
    }
    return edges;
  }
}
