package dev.hodos.core.gate;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.List;

/**
 * A gate whose finding on one page needs that page alone: it reads {@link SpecTree#page} for each
 * path, so a tree of any size is checked one page at a time.
 */
public interface PageGate extends Gate {

  GateResult run(SpecTree tree, String path);

  @Override
  default GateResult run(SpecTree tree) {
    List<Finding> findings = new ArrayList<>();
    List<String> notices = new ArrayList<>();
    if (tree.pages().isEmpty()) {
      return run(tree, "");
    }
    tree.pages()
        .forEach(path -> {
          GateResult result = run(tree, path);
          findings.addAll(result.findings());
          notices.addAll(result.notices());
        });
    return new GateResult(findings, notices.stream().distinct().toList());
  }
}
