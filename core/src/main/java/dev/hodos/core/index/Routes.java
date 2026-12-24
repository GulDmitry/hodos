package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.tree.Glob;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class Routes {

  private static final Pattern SPACE = Pattern.compile("\\s+");
  private static final Pattern WRAP = Pattern.compile("^[`'\"(\\[{<]+|[`'\")\\]}>,;:.!?]+$");
  private static final Comparator<Ranked> ORDER =
      Comparator.comparing((Ranked ranked) -> ranked.glob().isEmpty())
          .thenComparing(Ranked::score, Comparator.reverseOrder())
          .thenComparing(Ranked::capability);

  private final Index index;
  private final Synonyms synonyms;
  private final int top;
  private final int requirements;

  public Routes(Index index, int top, int requirements) {
    this.index = index;
    this.top = top;
    this.requirements = requirements;
    synonyms = new Synonyms(index.terms());
  }

  public String answer(String task) {
    List<String> paths =
        Arrays.stream(SPACE.split(task.strip()))
            .map(word -> WRAP.matcher(word).replaceAll(""))
            .map(word -> word.startsWith("./") ? word.substring(2) : word)
            .filter(word -> !word.isEmpty())
            .toList();
    SortedMap<String, Double> scores =
        Bm25.scores(index.postings(), synonyms.expanded(Words.of(task)));
    return index.nodes().stream()
        .filter(node -> node.kind() == NodeKind.CAPABILITY)
        .map(capability -> ranked(capability, paths, scores))
        .filter(ranked -> !ranked.glob().isEmpty() || ranked.score() > 0)
        .sorted(ORDER)
        .limit(top)
        .map(Ranked::line)
        .collect(Collectors.joining());
  }

  private Ranked ranked(IndexNode capability, List<String> paths, Map<String, Double> scores) {
    String glob =
        index.routes().stream()
            .filter(route -> route.capability().equals(capability.id()))
            .map(Route::glob)
            .filter(each -> paths.stream().anyMatch(new Glob(each)::matches))
            .findFirst()
            .orElse("");
    List<IndexNode> file =
        index.nodes().stream()
            .filter(node -> node.span().file().equals(capability.span().file()))
            .toList();
    double score =
        file.stream()
            .map(node -> scores.getOrDefault(node.id(), 0.0))
            .max(Comparator.naturalOrder())
            .orElse(0.0);
    List<String> best =
        file.stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .sorted(
                Comparator.comparing(
                        (IndexNode node) -> scores.getOrDefault(node.id(), 0.0),
                        Comparator.reverseOrder())
                    .thenComparingInt(node -> node.span().firstLine())
                    .thenComparing(IndexNode::id))
            .limit(requirements)
            .map(IndexNode::id)
            .toList();
    return new Ranked(capability.id(), glob, score, best);
  }

  private record Ranked(String capability, String glob, double score, List<String> best) {

    String line() {
      return capability
          + (glob.isEmpty() ? " search" : " governs " + glob)
          + (best.isEmpty() ? "" : ": " + String.join(" ", best))
          + "\n";
    }
  }
}
