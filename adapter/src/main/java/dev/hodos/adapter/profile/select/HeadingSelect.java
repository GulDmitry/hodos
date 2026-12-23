package dev.hodos.adapter.profile.select;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Plain;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class HeadingSelect implements Select {

  @Override
  public Stream<Node> nodes(NodeRule rule, List<Placed> placed) {
    return IntStream.range(0, placed.size())
        .filter(i ->
            placed.get(i).block() instanceof Heading heading
                && (rule.select().levels().isEmpty()
                    || rule.select().levels().contains(heading.level()))
                && placed.get(i).under(rule.select().underHeading()))
        .mapToObj(i -> node(rule, placed, i))
        .flatMap(Optional::stream);
  }

  private static Optional<Node> node(NodeRule rule, List<Placed> placed, int at) {
    Heading heading = (Heading) placed.get(at).block();
    int last = heading.span().lastLine();
    for (Placed next : placed.subList(at + 1, placed.size())) {
      if (next.block() instanceof Heading following && following.level() <= heading.level()) {
        break;
      }
      last = next.block().span().lastLine();
    }
    Span span = new Span(heading.span().file(), heading.span().firstLine(), last);
    String path =
        Stream.concat(placed.get(at).above().stream(), Stream.of(heading))
            .map(each -> Plain.text(each.inlines()))
            .collect(Collectors.joining(" > "));
    return Nodes.named(
        rule, span, rule.pattern(), Plain.text(heading.inlines()), Map.of("path", path));
  }
}
