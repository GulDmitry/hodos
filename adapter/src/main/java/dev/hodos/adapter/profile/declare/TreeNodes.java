package dev.hodos.adapter.profile.declare;

import dev.hodos.adapter.profile.hook.Hook;
import dev.hodos.adapter.profile.manifest.ManifestFacts;
import dev.hodos.adapter.profile.manifest.RangeOwners;
import dev.hodos.adapter.profile.role.Roled;
import dev.hodos.adapter.profile.role.Roles;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Declaration;
import dev.hodos.core.graph.Declarations;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.profile.Profile;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class TreeNodes {

  private final Roles roles;
  private final FileNodes nodes;
  private final RangeOwners owners = new RangeOwners();

  public TreeNodes(Profile profile, List<Hook> hooks) {
    roles = new Roles(profile);
    nodes = new FileNodes(profile, hooks);
  }

  public DeclaredTree declared(SortedMap<String, String> files) {
    List<Roled> roled = roles.roled(files);
    ManifestFacts manifests = roles.manifests(roled);
    List<Declared> declared =
        roled.stream().map(file -> nodes.declare(file, manifests.aliases())).toList();
    List<Declaration> declarations =
        declared.stream().flatMap(file -> file.declarations().stream()).toList();
    List<Node> built = declared.stream().flatMap(file -> file.nodes().stream()).toList();
    Set<CanonicalId> ids = built.stream().map(Node::id).collect(Collectors.toSet());
    List<Edge> hooked = declared.stream().flatMap(file -> file.hooked().edges().stream()).toList();
    return new DeclaredTree(
        declared,
        declarations,
        manifests,
        new Fragment(
            built,
            hooked.stream().map(edge -> checked(edge, ids::contains)).toList(),
            Stream.of(
                    owners.diagnostics(manifests.prefixes(), declarations).stream(),
                    declared.stream().flatMap(file -> file.hooked().diagnostics().stream()),
                    hooked.stream()
                        .filter(edge ->
                            !(edge.declares() && ids.contains(edge.from()))
                                && !joins(edge, ids::contains))
                        .map(edge ->
                            new Diagnostic(
                                "dangling-reference", edge.reference(), List.of(edge.span()))))
                .flatMap(each -> each)
                .toList()));
  }

  public List<String> manifestPaths(Collection<String> files) {
    return roles.manifestPaths(files);
  }

  public ManifestFacts manifests(SortedMap<String, String> files) {
    return roles.manifests(roles.roled(files));
  }

  public List<Roled> roled(String path, String text) {
    return roles.roled(new TreeMap<>(Map.of(path, text)));
  }

  public Declared declare(Roled file, ManifestFacts manifests) {
    return nodes.declare(file, manifests.aliases());
  }

  /** The facts of one declared page, its hooked edges joined against {@code lookup}. */
  public Fragment facts(Declared file, ManifestFacts manifests, Declarations lookup) {
    Predicate<CanonicalId> exists = id -> lookup.declares(id.value());
    List<Edge> hooked = file.hooked().edges();
    return new Fragment(
        file.nodes(),
        hooked.stream().map(edge -> checked(edge, exists)).toList(),
        Stream.of(
                owners.diagnostics(manifests.prefixes(), file.declarations()).stream(),
                file.hooked().diagnostics().stream(),
                hooked.stream()
                    .filter(edge ->
                        !(edge.declares() && exists.test(edge.from())) && !joins(edge, exists))
                    .map(edge ->
                        new Diagnostic(
                            "dangling-reference", edge.reference(), List.of(edge.span()))))
            .flatMap(each -> each)
            .toList());
  }

  private static Edge checked(Edge edge, Predicate<CanonicalId> ids) {
    return joins(edge, ids)
        ? edge
        : new Edge(
            edge.from(),
            edge.kind(),
            edge.to(),
            edge.span(),
            edge.reference(),
            edge.text(),
            false,
            edge.attributes());
  }

  private static boolean joins(Edge edge, Predicate<CanonicalId> ids) {
    return ids.test(edge.from()) && ids.test(edge.to());
  }
}
