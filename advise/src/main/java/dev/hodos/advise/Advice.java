package dev.hodos.advise;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class Advice {

  private static final Comparator<Recommendation> ORDER =
      Comparator.comparing((Recommendation recommendation) -> !recommendation.evidence().measured())
          .thenComparing(
              recommendation -> recommendation.clears().size(), Comparator.reverseOrder())
          .thenComparing(Recommendation::kind)
          .thenComparing(recommendation -> String.join("\n", recommendation.targets()));

  private final List<Recommender> recommenders;

  public Advice(List<Recommender> recommenders) {
    this.recommenders = List.copyOf(recommenders);
  }

  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    return recommenders.stream()
        .flatMap(recommender -> recommender.recommend(tree, findings).stream())
        .sorted(ORDER)
        .toList();
  }

  public static String text(List<Recommendation> recommendations) {
    Map<Boolean, List<Recommendation>> marked =
        recommendations.stream()
            .collect(Collectors.partitioningBy(each -> each.evidence().measured()));
    return group("measured:\n", marked.getOrDefault(true, List.of()), "")
        + group("unmeasured:\n", marked.getOrDefault(false, List.of()), "unmeasured, settled by ");
  }

  private static String group(String heading, List<Recommendation> group, String mark) {
    return group.isEmpty()
        ? ""
        : group.stream()
            .map(each ->
                "- %s: %s\n  change: %s\n  clears: %s\n  evidence: %s%s\n"
                    .formatted(
                        each.kind(),
                        targets(each),
                        each.change(),
                        String.join("; ", each.clears()),
                        mark,
                        each.evidence().source()))
            .collect(Collectors.joining("", heading, ""));
  }

  static String targets(Recommendation recommendation) {
    return recommendation.targets().stream()
        .map(target -> "`" + target + "`")
        .collect(Collectors.joining(", "));
  }
}
