package dev.hodos.core.index;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.Model;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class TestSummaryWriterBuilder {

  static final String GATES_AND_LINKS = "A\na\na\na\na\nB\nb\nb\nb\nb\n";

  SummaryWriter writer(Model model) {
    return new SummaryWriter(
        model, new Summary(200), new SummaryWriter.Asking("haiku", Duration.ofSeconds(1)));
  }

  Index gatesAndLinks() {
    return new TestIndexBuilder()
        .requirement("specs/check/spec.md", "Gates", 1, "check: Gates.")
        .requirement("specs/check/spec.md", "Links", 6, "check: Links.")
        .build();
  }

  List<String> zebraFound(String treeText) {
    Index index =
        new TestIndexBuilder()
            .node("check#requirement:gates", NodeKind.REQUIREMENT, "Gates", "A heading slug.")
            .node("check#requirement:links", NodeKind.REQUIREMENT, "Links", "An anchor resolves.")
            .build();
    Summaries summaries = zebraSummaries();
    return new Search(summaries.expanded(index, tree("specs/a/spec.md", treeText)), Dense.off())
        .ranked("zebra", Optional.empty());
  }

  private Summaries zebraSummaries() {
    return new Summaries(
        List.of(
            GeneratedSummary.of(
                "check#requirement:links",
                "Links resolve.\n",
                "check: A link resolves.",
                List.of("zebra crossing"),
                "haiku")));
  }

  FakeSpecTree tree(String text) {
    return tree("specs/check/spec.md", text);
  }

  FakeSpecTree tree(String path, String text) {
    return new FakeSpecTree(
        new Graph(List.of(), List.of(), List.of()), Map.of(), Map.of(path, text));
  }
}
