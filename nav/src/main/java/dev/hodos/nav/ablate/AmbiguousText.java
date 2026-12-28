package dev.hodos.nav.ablate;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import java.util.List;

final class AmbiguousText implements Injector {

  @Override
  public String defect() {
    return "ambiguous-link-text";
  }

  @Override
  public MutatedTree inject(SpecTree clean, Sample sample, Mutator mutator) {
    Rewrite rewrite = new Rewrite(clean, mutator);
    List<Edge> links =
        Injectors.links(clean).stream()
            .filter(link -> !link.text().isBlank())
            .filter(link ->
                rewrite.shows(
                    link.span().file(),
                    link.span().firstLine(),
                    line -> mutator.retext(line, link.reference(), link.text())))
            .toList();
    for (Edge link : sample.of(links)) {
      links.stream()
          .filter(other -> !other.to().equals(link.to()) && !other.text().equals(link.text()))
          .findFirst()
          .ifPresent(other -> retext(rewrite, mutator, link, other.text()));
    }
    return rewrite.tree();
  }

  private static void retext(Rewrite rewrite, Mutator mutator, Edge link, String text) {
    if (rewrite.line(
        link.span().file(),
        link.span().firstLine(),
        line -> mutator.retext(line, link.reference(), text))) {
      rewrite.edge(
          List.of(link),
          List.of(
              new Edge(
                  link.from(),
                  link.kind(),
                  link.to(),
                  link.span(),
                  link.reference(),
                  text,
                  link.resolved(),
                  link.attributes())));
      rewrite.injected();
    }
  }
}
