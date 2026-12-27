package dev.hodos.core.org.render;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.port.SpecFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Turns the graph of an organization into its pages: facts, skeletons, store indexes, top index.
 */
public final class OrgPages {

  private final Limits limits;
  private final Stores stores;
  private final CapabilitySpec skeleton;

  public OrgPages(Limits limits, SpecFormat format) {
    this.limits = limits;
    this.skeleton = new CapabilitySpec(format);
    this.stores = new Stores(limits);
  }

  public Generated generate(Graph graph) {
    return generate(graph, new Fragment(List.of(), List.of(), List.of()));
  }

  public Generated generate(Graph read, Fragment references) {
    Fragment calls = CallEdges.of(read);
    Graph graph =
        new Graph(
            read.nodes(),
            Stream.of(read.edges(), references.edges(), calls.edges())
                .flatMap(List::stream)
                .toList(),
            read.diagnostics());
    Planned planned = stores.plan(graph);
    FactPage facts = new FactPage(limits.nodeChars());
    List<Page> pages = new ArrayList<>();
    List<String> notices = new ArrayList<>();
    for (StorePlan store : planned.stores()) {
      for (Capability capability : store.capabilities()) {
        String folder = store.folder() + "/" + capability.name();
        String fingerprint = Fingerprint.of(capability);
        pages.add(new Page(folder + "/spec.md", skeleton.render(capability), fingerprint));
        pages.add(new Page(folder + "/facts.md", facts.render(capability), fingerprint));
      }
      pages.add(
          new Page(
              store.folder() + "/" + TopIndex.STORE_PAGE,
              StoreIndex.render(store),
              Fingerprint.of(store.capabilities().stream().map(Fingerprint::of))));
    }
    if (!planned.stores().isEmpty()) {
      pages.add(
          new Page(
              TopIndex.PATH,
              TopIndex.render(planned.stores()),
              Fingerprint.of(
                  planned.stores().stream()
                      .flatMap(store -> store.capabilities().stream())
                      .map(Fingerprint::of))));
    }
    Stream.of(references.diagnostics(), calls.diagnostics())
        .flatMap(List::stream)
        .forEach(each -> notices.add(each.code() + ": " + each.subject()));
    read.diagnostics().stream()
        .filter(each -> Diagnostic.UNPARSED_SOURCE.equals(each.code()))
        .map(each ->
            each.code()
                + ": "
                + each.subject()
                + ":"
                + each.spans().getFirst().firstLine()
                + " does not parse")
        .distinct()
        .sorted()
        .forEach(notices::add);
    TopIndex.over(planned.stores(), limits.fanOut()).ifPresent(notices::add);
    if (planned.unhomed() > 0) {
      notices.add(planned.unhomed() + " facts belong to no context and are on no page");
    }
    return new Generated(pages, notices);
  }
}
