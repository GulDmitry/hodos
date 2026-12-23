package dev.hodos.core.gate;

import dev.hodos.core.port.SpecTree;

/**
 * One deterministic check over a tree: no finding means the tree passes it. A fact the tree's
 * format does not give is a notice of the result, never a finding.
 */
public interface Gate {

  String id();

  GateResult run(SpecTree tree);
}
