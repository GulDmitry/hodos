package dev.hodos.nav.ablate;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

final class Retitled implements Injector {

  private static final String TITLE = "title";

  private final String defect;
  private final NodeKind kind;

  Retitled(String defect, NodeKind kind) {
    this.defect = defect;
    this.kind = kind;
  }

  @Override
  public String defect() {
    return defect;
  }

  @Override
  public MutatedTree inject(SpecTree clean, Sample sample, Mutator mutator) {
    Rewrite rewrite = new Rewrite(clean, mutator);
    List<Node> titled =
        clean.graph().nodes().stream()
            .filter(node -> node.kind() == kind && node.fields().containsKey(TITLE))
            .filter(node ->
                rewrite.shows(
                    node.span().file(),
                    node.span().firstLine(),
                    line -> mutator.retitle(line, title(node), title(node))))
            .toList();
    List<Node> picked = sample.of(titled).stream().limit(Math.max(0, titled.size() - 1)).toList();
    List<Node> donors = titled.stream().filter(node -> !picked.contains(node)).toList();
    picked.forEach(
        node -> retitle(rewrite, mutator, node, donors.get(picked.indexOf(node) % donors.size())));
    return rewrite.tree();
  }

  private void retitle(Rewrite rewrite, Mutator mutator, Node node, Node donor) {
    String old = title(node);
    String taken = title(donor);
    if (!rewrite.line(
        node.span().file(), node.span().firstLine(), line -> mutator.retitle(line, old, taken))) {
      return;
    }
    SortedMap<String, String> fields = new TreeMap<>(node.fields());
    fields.replaceAll((_, value) -> value.equals(old) ? taken : value);
    // A term's lint reads its id; a requirement's id is what a case's gold names.
    CanonicalId id =
        kind == NodeKind.TERM
            ? CanonicalId.declared(node.id().scope(), donor.id().local().orElse(taken))
            : node.id();
    rewrite.node(node, new Node(id, node.kind(), node.layer(), node.span(), fields));
    rewrite.injected();
  }

  private static String title(Node node) {
    return node.fields().getOrDefault(TITLE, "");
  }
}
