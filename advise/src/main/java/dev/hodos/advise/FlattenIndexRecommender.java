package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class FlattenIndexRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "the flatten-index ablation of `hodos nav`; docs/research/retrieval.md gives the"
              + " direction");
  private static final Pattern DEPTH = Pattern.compile("requirement `([^`]+)` is \\d+ links from ");

  private final Optional<String> entry;

  public FlattenIndexRecommender(Optional<String> entry) {
    this.entry = entry;
  }

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    List<Finding> deep =
        findings.stream()
            .filter(
                finding -> "navigability".equals(finding.gate()) && required(finding).isPresent())
            .sorted(Comparator.comparing((Finding finding) -> required(finding).orElseThrow()))
            .toList();
    return entry.stream()
        .filter(_ -> !deep.isEmpty())
        .map(page -> {
          List<String> targets = new ArrayList<>(List.of(page));
          deep.forEach(finding -> targets.add(required(finding).orElseThrow()));
          return new Recommendation(
              "flatten-index",
              targets,
              "link every page holding a requirement from `" + page + "`: a one-level index",
              deep.stream().map(Finding::reference).toList(),
              EVIDENCE);
        })
        .toList();
  }

  private static Optional<String> required(Finding finding) {
    Matcher depth = DEPTH.matcher(finding.message());
    return depth.lookingAt() ? Optional.of(depth.group(1)) : Optional.empty();
  }
}
