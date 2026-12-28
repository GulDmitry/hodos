package dev.hodos.nav.ablate;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

final class BrokenLink implements Injector {

  private static final String GONE = "-gone";

  @Override
  public String defect() {
    return "broken-link";
  }

  @Override
  public MutatedTree inject(SpecTree clean, Sample sample, Mutator mutator) {
    Rewrite rewrite = new Rewrite(clean, mutator);
    List<Edge> links =
        Injectors.links(clean).stream()
            .filter(link ->
                rewrite.shows(link.span().file(), link.span().firstLine(), broken(link, mutator)))
            .toList();
    for (Edge link : sample.of(links)) {
      if (rewrite.line(link.span().file(), link.span().firstLine(), broken(link, mutator))) {
        rewrite.edge(
            List.of(link),
            List.of(
                new Edge(
                    link.from(),
                    EdgeKind.LINKS,
                    new CanonicalId(link.to().value() + GONE),
                    link.span(),
                    link.reference() + GONE,
                    link.text(),
                    false,
                    link.attributes())));
        rewrite.injected();
      }
    }
    return rewrite.tree();
  }

  private static Function<String, Optional<String>> broken(Edge link, Mutator mutator) {
    return line -> mutator.relink(line, link.reference(), link.reference() + GONE);
  }
}
