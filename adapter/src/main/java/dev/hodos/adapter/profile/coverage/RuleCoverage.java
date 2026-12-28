package dev.hodos.adapter.profile.coverage;

import com.google.re2j.Pattern;
import dev.hodos.core.profile.FieldRule;
import dev.hodos.core.profile.MentionRule;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Profile;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class RuleCoverage {

  private final List<NodeRule> nodes;
  private final List<Pattern> mentions;

  public RuleCoverage(Profile profile) {
    nodes = profile.nodes();
    mentions =
        profile.mentions().text().stream().map(MentionRule::pattern).map(Pattern::compile).toList();
  }

  public SortedSet<String> rules() {
    Stream<String> fields =
        IntStream.range(0, nodes.size())
            .boxed()
            .flatMap(i ->
                nodes.get(i).fields().stream()
                    .filter(field -> field.edge().isPresent())
                    .map(field -> pointer(i, field)));
    return Stream.of(
            IntStream.range(0, nodes.size()).mapToObj(i -> "/nodes/" + i),
            fields,
            IntStream.range(0, mentions.size()).mapToObj(i -> "/mentions/" + i))
        .flatMap(each -> each)
        .collect(Collectors.toCollection(TreeSet::new));
  }

  public String node(NodeRule rule) {
    return "/nodes/" + nodes.indexOf(rule);
  }

  public String field(NodeRule rule, FieldRule field) {
    return pointer(nodes.indexOf(rule), field);
  }

  public Stream<String> mentions(String text) {
    return IntStream.range(0, mentions.size())
        .filter(i -> mentions.get(i).matcher(text).matches())
        .mapToObj(i -> "/mentions/" + i);
  }

  private static String pointer(int node, FieldRule field) {
    return "/nodes/" + node + "/fields/" + field.field().replace("~", "~0").replace("/", "~1");
  }
}
