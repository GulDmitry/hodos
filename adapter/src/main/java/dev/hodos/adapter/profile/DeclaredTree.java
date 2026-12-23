package dev.hodos.adapter.profile;

import dev.hodos.core.graph.Declaration;
import dev.hodos.core.graph.Fragment;
import java.util.List;

record DeclaredTree(
    List<Declared> files, List<Declaration> declarations, ManifestFacts manifests, Fragment facts) {

  DeclaredTree {
    files = List.copyOf(files);
    declarations = List.copyOf(declarations);
  }
}
