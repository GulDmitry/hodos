package dev.hodos.nav.ablate;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.stream.IntStream;

final class Deeper implements Injector {

  @Override
  public String defect() {
    return "depth";
  }

  @Override
  public MutatedTree inject(SpecTree clean, Sample sample, Mutator mutator) {
    Rewrite rewrite = new Rewrite(clean, mutator);
    List<Edge> picked =
        sample.of(
            Injectors.links(clean).stream()
                .filter(link ->
                    rewrite.shows(
                        link.span().file(),
                        link.span().firstLine(),
                        line -> mutator.relink(line, link.reference(), link.reference())))
                .toList());
    picked.forEach(link -> via(rewrite, mutator, link));
    return rewrite.tree();
  }

  private static void via(Rewrite rewrite, Mutator mutator, Edge link) {
    String file = link.span().file();
    String folder = file.substring(0, file.lastIndexOf('/') + 1);
    String base = file.substring(folder.length());
    String extension = base.contains(".") ? base.substring(base.lastIndexOf('.')) : "";
    String name =
        IntStream.iterate(1, number -> number + 1)
            .mapToObj(number -> "via-" + number + extension)
            .filter(each -> !rewrite.holds(folder + each))
            .findFirst()
            .orElseThrow();
    String via = folder + name;
    if (!rewrite.line(
        file, link.span().firstLine(), line -> mutator.relink(line, link.reference(), name))) {
      return;
    }
    String onward =
        link.reference().startsWith("#")
            ? file.substring(folder.length()) + link.reference()
            : link.reference();
    String page = mutator.page(link.text(), onward);
    int last = (int) page.lines().count();
    rewrite.page(
        new Node(new CanonicalId(via), NodeKind.DOCUMENT, "", new Span(via, 1, last)), page);
    rewrite.edge(
        List.of(link),
        List.of(
            new Edge(
                link.from(),
                EdgeKind.LINKS,
                new CanonicalId(via),
                link.span(),
                name,
                link.text(),
                true,
                link.attributes()),
            new Edge(
                new CanonicalId(via),
                EdgeKind.LINKS,
                link.to(),
                new Span(via, last, last),
                onward,
                link.text(),
                true,
                link.attributes())));
    rewrite.injected();
  }
}
