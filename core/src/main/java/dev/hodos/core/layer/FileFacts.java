package dev.hodos.core.layer;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

public final class FileFacts {

  private final SortedMap<String, String> files;
  private final FileReader reader;
  private final Function<List<Node>, List<Node>> derived;
  private @Nullable Graph read;

  public FileFacts(
      SortedMap<String, String> files,
      FileReader reader,
      Function<List<Node>, List<Node>> derived) {
    this.files = new TreeMap<>(files);
    this.reader = reader;
    this.derived = derived;
  }

  public boolean isEmpty() {
    return files.isEmpty();
  }

  public Graph graph() {
    Graph facts = read;
    if (facts == null) {
      List<Node> nodes = new ArrayList<>();
      List<Diagnostic> diagnostics = new ArrayList<>();
      files.forEach((file, text) -> reader.read(file, text, nodes, diagnostics));
      nodes.addAll(derived.apply(List.copyOf(nodes)));
      facts = new Graph(nodes, List.of(), diagnostics);
      read = facts;
    }
    return facts;
  }

  public Optional<CanonicalId> held(CanonicalId id) {
    return graph().nodes().stream().map(Node::id).filter(id::equals).findFirst();
  }

  @FunctionalInterface
  public interface FileReader {
    void read(String file, String text, List<Node> nodes, List<Diagnostic> diagnostics);
  }
}
