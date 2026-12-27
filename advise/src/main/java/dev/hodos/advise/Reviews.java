package dev.hodos.advise;

import dev.hodos.core.advise.Advised;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Review;
import dev.hodos.core.finding.Finding;
import java.util.List;
import java.util.stream.Collectors;

public final class Reviews {

  private Reviews() {}

  public static Review of(List<Finding> findings, List<Recommendation> recommendations) {
    List<Advised> advised =
        findings.stream()
            .map(finding ->
                new Advised(
                    finding,
                    recommendations.stream()
                        .filter(each -> each.clears().contains(finding.reference()))
                        .toList()))
            .toList();
    return new Review(
        advised,
        recommendations.stream()
            .filter(
                each -> advised.stream().noneMatch(entry -> entry.recommendations().contains(each)))
            .toList());
  }

  public static String text(Review review) {
    return review.findings().stream()
            .map(entry ->
                entry.recommendations().stream()
                    .map(Reviews::beside)
                    .collect(Collectors.joining("", entry.finding().printed() + "\n", "")))
            .collect(Collectors.joining())
        + Advice.text(review.others());
  }

  private static String beside(Recommendation recommendation) {
    return "  advice: %s %s: %s%s\n"
        .formatted(
            recommendation.kind(),
            Advice.targets(recommendation),
            recommendation.change(),
            mark(recommendation));
  }

  private static String mark(Recommendation recommendation) {
    if (recommendation.evidence().measured()) {
      return "";
    }
    return recommendation.evidence().harmful() ? " [harmful]" : " [unmeasured]";
  }
}
