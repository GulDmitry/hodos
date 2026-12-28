package dev.hodos.nav.ablate;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;

final class Rewrite {

  private final SpecTree clean;
  private final Mutator mutator;
  private final Map<String, List<String>> pages = new TreeMap<>();
  private final List<Node> nodes;
  private final List<Edge> edges;
  private int injected;

  Rewrite(SpecTree clean, Mutator mutator) {
    this.clean = clean;
    this.mutator = mutator;
    nodes = new ArrayList<>(clean.graph().nodes());
    edges = new ArrayList<>(clean.graph().edges());
  }

  boolean shows(String file, int line, Function<String, Optional<String>> change) {
    List<String> lines = lines(file);
    return line >= 1 && line <= lines.size() && change.apply(lines.get(line - 1)).isPresent();
  }

  boolean line(String file, int line, Function<String, Optional<String>> change) {
    List<String> lines = lines(file);
    if (line < 1 || line > lines.size() + 1) {
      return false;
    }
    if (line > lines.size()) {
      Optional<String> appended = change.apply("");
      appended.ifPresent(lines::add);
      return appended.isPresent();
    }
    Optional<String> changed = change.apply(lines.get(line - 1));
    changed.ifPresent(text -> lines.set(line - 1, text));
    return changed.isPresent();
  }

  boolean holds(String path) {
    return pages.containsKey(path) || clean.holds(path);
  }

  void page(Node document, String text) {
    pages.put(document.span().file(), new ArrayList<>(text.lines().toList()));
    nodes.add(document);
  }

  void node(Node old, Node now) {
    nodes.set(nodes.indexOf(old), now);
    edges.replaceAll(edge ->
        new Edge(
            edge.from().equals(old.id()) ? now.id() : edge.from(),
            edge.kind(),
            edge.to().equals(old.id()) ? now.id() : edge.to(),
            edge.span(),
            edge.reference(),
            edge.text(),
            edge.resolved(),
            edge.attributes()));
  }

  void remove(Predicate<Node> gone) {
    List<Node> removed = nodes.stream().filter(gone).toList();
    nodes.removeAll(removed);
    edges.removeIf(edge ->
        removed.stream()
            .anyMatch(node -> node.id().equals(edge.from()) || node.id().equals(edge.to())));
  }

  void edge(List<Edge> old, List<Edge> now) {
    edges.removeAll(old);
    edges.addAll(now);
  }

  void injected() {
    injected++;
  }

  MutatedTree tree() {
    Map<String, String> texts = new TreeMap<>();
    Map<String, DocumentTree> documents = new TreeMap<>();
    pages.forEach((path, lines) -> {
      String text = String.join("\n", lines) + "\n";
      texts.put(path, text);
      mutator.document(path, text).ifPresent(document -> documents.put(path, document));
    });
    return new MutatedTree(
        clean,
        new Mutation(
            new Graph(nodes, edges, clean.graph().diagnostics()), texts, documents, injected));
  }

  private List<String> lines(String file) {
    return pages.computeIfAbsent(
        file, path -> new ArrayList<>(clean.text(path).orElse("").lines().toList()));
  }
}
