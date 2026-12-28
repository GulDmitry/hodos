package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.PageGate;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Prose;
import dev.hodos.core.tree.Text;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class CitedLinesGate implements PageGate {

  private static final String ID = "lines";
  private static final String LINE = "(?i:lines?) \\d+";

  private final Pattern citation;

  public CitedLinesGate(List<String> extensions) {
    String file = "(?:[\\w.-]+/)*[\\w-]+\\.(?:" + String.join("|", extensions) + ")";
    citation =
        extensions.isEmpty()
            ? Pattern.compile("(?!)")
            : Pattern.compile(
                "(?<![\\w./-])"
                    + file
                    + "(?:(?::|#L)\\d+|,? "
                    + LINE
                    + "\\b)"
                    + "|\\b"
                    + LINE
                    + " (?:of|in) "
                    + file
                    + "\\b");
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree, String path) {
    return GateResult.of(
        tree.page(path).nodes().stream()
            .filter(node -> node.kind() == NodeKind.DOCUMENT)
            .flatMap(_ -> tree.document(path).stream())
            .flatMap(Prose::texts)
            .flatMap(this::citations)
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private Stream<Finding> citations(Text text) {
    return citation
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
