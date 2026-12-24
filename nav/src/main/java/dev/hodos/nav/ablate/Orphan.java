package dev.hodos.nav.ablate;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

final class Orphan implements Injector {

  @Override
  public String defect() {
    return "orphan";
  }

  @Override
  public MutatedTree inject(SpecTree clean, Sample sample, Mutator mutator) {
    Map<String, String> files =
        clean.graph().nodes().stream()
            .collect(
                Collectors.toMap(
                    node -> node.id().value(), node -> node.span().file(), (one, _) -> one));
    Map<String, List<Edge>> inbound =
        Injectors.links(clean).stream()
            .filter(link -> files.containsKey(link.to().value()))
            .filter(link -> !link.span().file().equals(files.get(link.to().value())))
            .collect(Collectors.groupingBy(link -> files.get(link.to().value())));
    Rewrite rewrite = new Rewrite(clean, mutator);
    List<String> pages =
        clean.graph().nodes().stream()
            .map(node -> node.span().file())
            .distinct()
            .filter(inbound::containsKey)
            .filter(page ->
                inbound.getOrDefault(page, List.of()).stream()
                    .allMatch(link ->
                        rewrite.shows(
                            link.span().file(),
                            link.span().firstLine(),
                            line -> mutator.unlink(line, link.reference()))))
            .toList();
    for (String page : sample.of(pages)) {
      for (Edge link : inbound.getOrDefault(page, List.of())) {
        if (rewrite.line(
            link.span().file(),
            link.span().firstLine(),
            line -> mutator.unlink(line, link.reference()))) {
          rewrite.edge(List.of(link), List.of());
        }
      }
      rewrite.injected();
    }
    return rewrite.tree();
  }
}
