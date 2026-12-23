package dev.hodos.adapter.profile.declare;

import dev.hodos.adapter.profile.manifest.ManifestFacts;
import dev.hodos.core.graph.Declaration;
import dev.hodos.core.graph.Fragment;
import java.util.List;

public record DeclaredTree(
    List<Declared> files, List<Declaration> declarations, ManifestFacts manifests, Fragment facts) {

  public DeclaredTree {
    files = List.copyOf(files);
    declarations = List.copyOf(declarations);
  }
}
