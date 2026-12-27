package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class FlattenIndexRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "the flatten-index ablation of `hodos nav`; docs/research/retrieval.md gives the"
              + " direction");
  private static final Pattern DEPTH = Pattern.compile("requirement `([^`]+)` is \\d+ links from ");

  private static final Pattern NAMED = Pattern.compile("`([^`]+)`");

  private final List<String> entries;

  public FlattenIndexRecommender(List<String> entries) {
    this.entries = List.copyOf(entries);
  }

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    List<Finding> deep =
        findings.stream()
            .filter(
                finding -> "navigability".equals(finding.gate()) && required(finding).isPresent())
            .sorted(Comparator.comparing((Finding finding) -> required(finding).orElseThrow()))
            .toList();
    if (entries.isEmpty()) {
      return List.of();
    }
    Map<String, List<Finding>> byPage = new TreeMap<>();
    deep.forEach(
        finding -> byPage.computeIfAbsent(page(finding), _ -> new ArrayList<>()).add(finding));
    return byPage.entrySet().stream()
        .map(entry -> flattened(entry.getKey(), entry.getValue()))
        .toList();
  }

  private static Recommendation flattened(String index, List<Finding> findings) {
    List<String> targets = new ArrayList<>(List.of(index));
    findings.forEach(finding -> targets.add(required(finding).orElseThrow()));
    return new Recommendation(
        "flatten-index",
        targets,
        "link every page holding a requirement from `" + index + "`: a one-level index",
        findings.stream().map(Finding::reference).toList(),
        EVIDENCE);
  }

  private static String page(Finding finding) {
    String message = finding.message();
    List<String> pages = new ArrayList<>();
    Matcher named = NAMED.matcher(message.substring(message.indexOf(" links from the index ")));
    while (named.find()) {
      pages.add(named.group(1));
    }
    return pages.stream()
        .filter(page -> finding.path().startsWith(page.substring(0, page.lastIndexOf('/') + 1)))
        .max(Comparator.comparingInt(String::length))
        .orElse(pages.getFirst());
  }

  private static Optional<String> required(Finding finding) {
    Matcher depth = DEPTH.matcher(finding.message());
    return depth.lookingAt() ? Optional.of(depth.group(1)) : Optional.empty();
  }
}
