package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class MoveToOwnerRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "the move-to-owner ablation of `hodos nav`; docs/research/format-profiles.md, Name"
              + " resolution, gives the direction");
  private static final Pattern OUTSIDE =
      Pattern.compile("id `(.+) is owned by (.+)` is declared outside the file owning its range");

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    Map<String, List<Finding>> moves = new TreeMap<>();
    findings.stream()
        .filter(finding -> "structure".equals(finding.gate()))
        .forEach(finding -> {
          Matcher outside = OUTSIDE.matcher(finding.message());
          if (outside.lookingAt()) {
            moves
                .computeIfAbsent(finding.path() + "\n" + outside.group(2), _ -> new ArrayList<>())
                .add(finding);
          }
        });
    return moves.entrySet().stream().map(move -> moved(move.getKey(), move.getValue())).toList();
  }

  private static Recommendation moved(String files, List<Finding> findings) {
    String from = files.substring(0, files.indexOf('\n'));
    String owner = files.substring(files.indexOf('\n') + 1);
    List<String> ids =
        findings.stream()
            .map(finding -> {
              Matcher outside = OUTSIDE.matcher(finding.message());
              return outside.lookingAt() ? outside.group(1) : finding.message();
            })
            .sorted()
            .toList();
    List<String> targets = new ArrayList<>(List.of(from, owner));
    targets.addAll(ids);
    return new Recommendation(
        "move-to-owner",
        targets,
        "move "
            + ids.stream().map(id -> "`" + id + "`").collect(Collectors.joining(", "))
            + " from `"
            + from
            + "` to `"
            + owner
            + "`, the file owning their range",
        findings.stream().map(Finding::reference).toList(),
        EVIDENCE);
  }
}
