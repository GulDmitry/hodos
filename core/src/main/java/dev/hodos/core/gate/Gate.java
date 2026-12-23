package dev.hodos.core.gate;

import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.List;

/** One deterministic check over a tree: no finding means the tree passes it. */
public interface Gate {

  String id();

  List<Finding> findings(SpecTree tree);
}
