package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Prose;
import dev.hodos.core.tree.Text;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class CitedLinesGate implements Gate {

  private static final String ID = "lines";
  private static final String FILE =
      "(?:[\\w.-]+/)*[\\w-]+\\."
          + "(?:java|kt|kts|groovy|gradle|py|js|jsx|ts|tsx|go|rs|rb|c|h|cc|cpp|hpp|cs|swift"
          + "|scala|php|sh|sql|xml|yml|yaml|json|toml|md|txt)";
  private static final String LINE = "(?i:lines?) \\d+";
  private static final Pattern CITATION =
      Pattern.compile(
          "(?<![\\w./-])"
              + FILE
              + "(?:(?::|#L)\\d+|,? "
              + LINE
              + "\\b)"
              + "|\\b"
              + LINE
              + " (?:of|in) "
              + FILE
              + "\\b");

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    return GateResult.of(
        tree.graph().nodes().stream()
            .filter(node -> node.kind() == NodeKind.DOCUMENT)
            .flatMap(node -> tree.document(node.span().file()).stream())
            .flatMap(Prose::of)
            .flatMap(List::stream)
            .filter(Text.class::isInstance)
            .map(Text.class::cast)
            .flatMap(CitedLinesGate::citations)
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static Stream<Finding> citations(Text text) {
    return CITATION
        .matcher(text.text())
        .results()
        .map(match ->
            new Finding(
                ID,
                text.span().file(),
                text.span().firstLine(),
                "citation `" + match.group() + "` names a line, which the next edit moves"));
  }
}
