package dev.hodos.adapter.structurizr;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.OrgSettings;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.Context;
import dev.hodos.core.org.Mount;
import dev.hodos.core.org.Organization;
import dev.hodos.core.org.Ownership;
import dev.hodos.core.port.LayerSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

/**
 * The architecture model joined to the mounted repositories: the model's facts, the repository and
 * context nodes, and the {@code owns} and {@code part-of} edges between them. A container no mount
 * owns is no parse error, so {@link #ownership()} holds it, not {@link #facts()}.
 */
public final class OrganizationLayer implements LayerSource {

  private final WorkspaceLayer architecture;
  private final List<Mount> mounts;
  private final List<Context> contexts;
  private @Nullable Fragment joined;

  public OrganizationLayer(
      WorkspaceLayer architecture, List<Mount> mounts, List<Context> contexts) {
    this.architecture = architecture;
    this.mounts = List.copyOf(mounts);
    this.contexts = List.copyOf(contexts);
  }

  public static OrganizationLayer of(Path root, OrgSettings org, List<Mount> mounted) {
    SortedMap<String, String> exports = new TreeMap<>();
    org.model().ifPresent(model -> exports.put(model, model(root, model)));
    return new OrganizationLayer(new WorkspaceLayer(exports), mounted, org.contexts());
  }

  @Override
  public Set<NodeKind> kinds() {
    Set<NodeKind> kinds = EnumSet.noneOf(NodeKind.class);
    Set<NodeKind> held = architecture.kinds();
    if (!held.isEmpty()) {
      kinds.addAll(held);
      kinds.add(NodeKind.REPOSITORY);
      kinds.add(NodeKind.CONTEXT);
    }
    return kinds;
  }

  @Override
  public Graph facts() {
    Graph model = architecture.facts();
    if (!model.diagnostics().isEmpty()) {
      return model;
    }
    Fragment join = ownership();
    List<Node> nodes = new ArrayList<>(model.nodes());
    nodes.addAll(join.nodes());
    List<Edge> edges = new ArrayList<>(model.edges());
    edges.addAll(join.edges());
    return new Graph(nodes, edges, List.of());
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    return architecture.named(word);
  }

  public Fragment ownership() {
    Fragment join = joined;
    if (join == null) {
      join = new Ownership(new Organization(architecture.facts(), mounts, contexts)).join();
      joined = join;
    }
    return join;
  }

  private static String model(Path root, String model) {
    Path file = root.resolve(model);
    if (!Files.isRegularFile(file)) {
      throw new ConfigurationException("key `org.model` names no file: " + model);
    }
    try {
      return model.endsWith(".dsl") ? new DslWorkspace(file).json() : Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
