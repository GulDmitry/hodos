package dev.hodos.check;

import dev.hodos.core.config.Hidden;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.tree.EntryFile;
import java.util.List;
import java.util.Set;

// The findings of the hidden gate over an empty tree and one agent file named AGENTS.md.
final class TestHiddenFindingsBuilder {

  private final String text;

  TestHiddenFindingsBuilder(String text) {
    this.text = text;
  }

  List<Finding> build() {
    FakeSpecTree tree = new FakeSpecTree(new TestGraphBuilder().build(), Set.of());
    EntryFile rules = new EntryFile("AGENTS.md", text, List.of());
    return new HiddenGate(new Hidden(Hidden.defaultCues(), List.of()), List.of(rules))
        .run(tree)
        .findings();
  }
}
