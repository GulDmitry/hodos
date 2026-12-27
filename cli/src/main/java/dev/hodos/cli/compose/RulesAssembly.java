package dev.hodos.cli.compose;

import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.adapter.rdf.JenaShapes;
import dev.hodos.check.RulesGate;
import dev.hodos.core.gate.Gate;
import java.nio.file.Path;
import java.util.List;

public final class RulesAssembly {

  private RulesAssembly() {}

  // A lambda, not a constructor reference, so no RDF class loads while no shape is named.
  public static Gate gate(Path root, List<String> globs) {
    return new RulesGate(new TreeFiles(root).texts(globs), files -> new JenaShapes(files));
  }
}
