package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Measured;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class Advice {

  private static final Comparator<Recommendation> ORDER =
      Comparator.comparing((Recommendation recommendation) -> !recommendation.evidence().measured())
          .thenComparing(
              recommendation -> recommendation.clears().size(), Comparator.reverseOrder())
          .thenComparing(Recommendation::kind)
          .thenComparing(recommendation -> String.join("\n", recommendation.targets()));

  private final List<Recommender> recommenders;
  private final Function<String, Optional<Measured>> records;

  public Advice(List<Recommender> recommenders, Function<String, Optional<Measured>> records) {
    this.recommenders = List.copyOf(recommenders);
    this.records = records;
  }

  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    return recommenders.stream()
        .flatMap(recommender -> recommender.recommend(tree, findings).stream())
        .map(this::marked)
        .sorted(ORDER)
        .toList();
  }

  private Recommendation marked(Recommendation recommendation) {
    return records
        .apply(recommendation.kind())
        .map(measured ->
            new Recommendation(
                recommendation.kind(),
                recommendation.targets(),
                recommendation.change(),
                recommendation.clears(),
                evidence(measured)))
        .orElse(recommendation);
  }

  public static String text(List<Recommendation> recommendations) {
    Map<String, List<Recommendation>> marked =
        recommendations.stream().collect(Collectors.groupingBy(Advice::heading));
    return group("measured:\n", marked.getOrDefault("measured", List.of()), "")
        + group(
            "unmeasured:\n",
            marked.getOrDefault("unmeasured", List.of()),
            "unmeasured, settled by ")
        + group("harmful:\n", marked.getOrDefault("harmful", List.of()), "");
  }

  private static String heading(Recommendation recommendation) {
    if (recommendation.evidence().measured()) {
      return "measured";
    }
    return recommendation.evidence().harmful() ? "harmful" : "unmeasured";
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

  private static Evidence evidence(Measured measured) {
    String figures =
        String.format(
            Locale.ROOT,
            "paired change %.3f, standard error %.3f",
            measured.change(),
            measured.error());
    String record = "`" + measured.record() + "`: " + figures;
    if (measured.change() + measured.error() < 0) {
      return new Evidence(false, true, "harmful, " + record);
    }
    return new Evidence(
        true, (Math.abs(measured.change()) > measured.error() ? "" : "no effect, ") + record);
  }
}
