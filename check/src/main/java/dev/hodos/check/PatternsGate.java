package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.PageGate;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.port.SpecPage;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The statement of a requirement, its first sentence, follows one of the five EARS patterns:
 * ubiquitous, event-driven, state-driven, unwanted behaviour, optional feature; a sentence may join
 * them. Advisory and unmeasured: its precision decides whether the check stays.
 */
public final class PatternsGate implements PageGate {

  private static final String ID = "patterns";
  private static final Pattern SENTENCE_END = Pattern.compile("(?<=[.!?])\\s+");
  private static final Pattern SHALL =
      Pattern.compile("\\b(shall|must|should|may)\\b", Pattern.CASE_INSENSITIVE);
  private static final Pattern KEYWORD =
      Pattern.compile(
          "^(when|while|if|where)\\b.*,\\s*(then\\s+)?.+\\b(shall|must|should|may)\\b.*$");
  private static final Pattern UBIQUITOUS =
      Pattern.compile("^(?!(when|while|if|where)\\b)\\S+.*\\b(shall|must|should|may)\\b.*$");

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree, String path) {
    List<Finding> found = new ArrayList<>();
    Map<Node, List<Requirements.Line>> statements =
        Requirements.statements(tree, held(tree.page(path)));
    for (Map.Entry<Node, List<Requirements.Line>> held : statements.entrySet()) {
      Node requirement = held.getKey();
      List<Requirements.Line> lines =
          held.getValue().stream()
              .skip(1)
              .filter(line -> !line.text().isBlank() && !line.text().strip().startsWith("<!--"))
              .toList();
      if (lines.isEmpty()) {
        continue;
      }
      String text =
          lines.stream().map(line -> line.text().strip()).collect(Collectors.joining(" "));
      Arrays.stream(SENTENCE_END.split(text))
          .limit(1)
          .filter(sentence -> !matches(sentence))
          .forEach(sentence -> found.add(refusal(requirement, lines.getFirst(), sentence)));
    }
    found.sort(Comparator.comparing(Finding::path).thenComparingInt(Finding::line));
    return GateResult.of(found);
  }

  private static Graph held(SpecPage page) {
    return new Graph(page.nodes(), page.edges(), page.diagnostics());
  }

  private Finding refusal(Node requirement, Requirements.Line first, String sentence) {
    return new Finding(
        ID,
        requirement.span().file(),
        first.number(),
        SHALL.matcher(sentence).find()
            ? "the sentence matches none of the five EARS patterns: `" + sentence + "`"
            : "the sentence has no `shall`, so it matches no EARS pattern: `" + sentence + "`");
  }

  private static boolean matches(String sentence) {
    String text = sentence.strip().toLowerCase(Locale.ROOT);
    return KEYWORD.matcher(text).matches() || UBIQUITOUS.matcher(text).matches();
  }
}
