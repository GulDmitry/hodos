package dev.hodos.core.org;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Set;

final class TestCallsBuilder {

  final CanonicalId webRepository = new CanonicalId("#repository:web");
  final CanonicalId apiRepository = new CanonicalId("#repository:api");
  final CanonicalId web = new CanonicalId("#container:shop/web");
  final CanonicalId api = new CanonicalId("#container:shop/api");
  final Span at = new Span("web/src/client.ts", 4, 4);
  final List<Edge> owns =
      List.of(
          new Edge(webRepository, EdgeKind.OWNS, web, at, "", ""),
          new Edge(apiRepository, EdgeKind.OWNS, api, at, "", ""));
  final CanonicalId billingRepository = new CanonicalId("#repository:billing");
  final CanonicalId billing = new CanonicalId("#container:shop/billing");
  final List<Edge> withBilling =
      List.of(
          owns.getFirst(),
          owns.getLast(),
          new Edge(billingRepository, EdgeKind.OWNS, billing, at, "", ""));

  Fragment webCallingOrders(List<Edge> owners) {
    return Calls.join(
        owners,
        List.of(
            new Calls.Surface(
                new CanonicalId("#repository:web"),
                Set.of(),
                List.of(new Calls.Call("GET /orders", new Span("web/src/client.ts", 4, 4))),
                List.of(),
                Set.of()),
            new Calls.Surface(
                new CanonicalId("#repository:api"),
                Set.of("GET /orders"),
                List.of(),
                List.of(),
                Set.of())));
  }

  Fragment webCalling(String call, Set<String> served) {
    return Calls.join(
        owns,
        List.of(
            new Calls.Surface(
                webRepository, Set.of(), List.of(new Calls.Call(call, at)), List.of(), Set.of()),
            new Calls.Surface(apiRepository, served, List.of(), List.of(), Set.of())));
  }
}
