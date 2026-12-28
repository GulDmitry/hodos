package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Node;
import dev.hodos.core.org.render.Aggregates;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class SplitByAggregateRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "docs/research/organization-spec.md: a capability is an aggregate; unmeasured, no `nav`"
              + " arm has compared it with another split");
  private static final int MIN_PARTS = 2;
  private static final Pattern PAGE = Pattern.compile("page `([^`]+)` ");

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    Aggregates aggregates = new Aggregates(tree.graph());
    List<Recommendation> advised = new ArrayList<>();
    findings.stream()
        .filter(finding -> "size".equals(finding.gate()))
        .forEach(finding -> {
          Matcher page = PAGE.matcher(finding.message());
          if (page.lookingAt()) {
            advise(page.group(1), FactRows.on(tree, page.group(1)), aggregates, finding)
                .ifPresent(advised::add);
          }
        });
    return advised;
  }

  private static Optional<Recommendation> advise(
      String page, List<Node> facts, Aggregates aggregates, Finding finding) {
    Map<String, Long> counts =
        facts.stream()
            .map(aggregates::of)
            .filter(name -> !name.isEmpty())
            .collect(Collectors.groupingBy(name -> name, TreeMap::new, Collectors.counting()));
    if (counts.size() < MIN_PARTS) {
      return Optional.empty();
    }
    List<String> names =
        counts.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
            .map(Map.Entry::getKey)
            .toList();
    List<String> targets = new ArrayList<>(List.of(page));
    targets.addAll(names);
    return Optional.of(
        new Recommendation(
            "split-by-aggregate",
            targets,
            "split `"
                + page
                + "` by aggregate: "
                + names.stream()
                    .map(name -> "`" + name + "` (" + counts.get(name) + " facts)")
                    .collect(Collectors.joining(", ")),
            List.of(finding.reference()),
            EVIDENCE));
  }
}
