package dev.hodos.nav.ablate;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.tree.DocumentTree;
import java.util.Map;

public record Mutation(
    Graph graph, Map<String, String> texts, Map<String, DocumentTree> documents, int injected) {

  public Mutation {
    texts = Map.copyOf(texts);
    documents = Map.copyOf(documents);
  }
}
