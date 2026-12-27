package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.PageGate;
import java.util.List;

final class TestPageByPageBuilder {

  private final PageGate gate;
  private final FakeSpecTree tree;

  TestPageByPageBuilder(PageGate gate, FakeSpecTree tree) {
    this.gate = gate;
    this.tree = tree;
  }

  List<Finding> pageByPage() {
    return tree.pages().stream().flatMap(path -> gate.run(tree, path).findings().stream()).toList();
  }

  List<Finding> whole() {
    return gate.run(tree).findings();
  }
}
