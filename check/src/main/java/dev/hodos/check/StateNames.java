package dev.hodos.check;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

final class StateNames {

  private static final Pattern CODE = Pattern.compile("`([^`]+)`");
  private static final Pattern NEGATION =
      Pattern.compile(
          "(?<![\\p{L}\\p{N}])(?:not|never|no longer|cannot|nor)(?![\\p{L}\\p{N}])|n't",
          Pattern.CASE_INSENSITIVE);

  private final Set<String> entities;

  StateNames(List<Node> nodes) {
    entities =
        Machines.ofKind(nodes, NodeKind.STATE).stream()
            .map(state -> Machines.field(state, "entity").toLowerCase(Locale.ROOT))
            .collect(Collectors.toSet());
  }

  List<Machines.Named> named(String clause) {
    return mentions(clause).stream().map(Mention::named).toList();
  }

  List<Machines.Named> set(String clause) {
    return mentions(clause).stream()
        .filter(mention -> !mention.negated())
        .map(Mention::named)
        .toList();
  }

  private List<Mention> mentions(String clause) {
    if (entities.isEmpty()) {
      return List.of();
    }
    List<MatchResult> found =
        words(entities, Pattern.CASE_INSENSITIVE)
            .matcher(CODE.matcher(clause).replaceAll(code -> " ".repeat(code.group().length())))
            .results()
            .toList();
    return IntStream.range(0, found.size())
        .boxed()
        .flatMap(at ->
            mentionAfter(
                clause,
                found.get(at),
                at + 1 < found.size() ? found.get(at + 1).start() : clause.length())
                .stream())
        .toList();
  }

  private Optional<Mention> mentionAfter(String clause, MatchResult entity, int end) {
    String rest = clause.substring(entity.end(), end).lines().findFirst().orElse("");
    return CODE.matcher(rest)
        .results()
        .findFirst()
        .map(code ->
            new Mention(
                new Machines.Named(entity.group(), code.group(1)),
                NEGATION.matcher(rest.substring(0, code.start())).find()));
  }

  static Pattern words(Collection<String> words, int flags) {
    return Pattern.compile(
        words.stream()
            .sorted(Comparator.comparingInt(String::length).reversed())
            .map(Pattern::quote)
            .collect(Collectors.joining("|", "(?<![\\p{L}\\p{N}])(?:", ")(?![\\p{L}\\p{N}])")),
        flags);
  }

  private record Mention(Machines.Named named, boolean negated) {}
}
