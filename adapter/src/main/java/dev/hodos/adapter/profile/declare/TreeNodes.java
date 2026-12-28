package dev.hodos.adapter.profile.declare;

import dev.hodos.adapter.profile.hook.Hook;
import dev.hodos.adapter.profile.manifest.ManifestFacts;
import dev.hodos.adapter.profile.role.Roled;
import dev.hodos.adapter.profile.role.Roles;
import dev.hodos.core.graph.Declaration;
import dev.hodos.core.graph.Declarations;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.profile.Profile;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

public final class TreeNodes {

  private final Roles roles;
  private final FileNodes nodes;
  private final HookFacts hookFacts = new HookFacts();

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
    return new DeclaredTree(
        declared, declarations, manifests, hookFacts.ofTree(declared, manifests));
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
    return hookFacts.against(List.of(file), manifests, lookup);
  }
}
