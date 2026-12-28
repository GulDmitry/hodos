package dev.hodos.core.org;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Set;

record TestCallsBuilder(
    CanonicalId webRepository,
    CanonicalId apiRepository,
    CanonicalId web,
    CanonicalId api,
    Span at,
    CanonicalId billingRepository,
    CanonicalId billing) {

  TestCallsBuilder() {
    this(
        new CanonicalId("#repository:web"),
        new CanonicalId("#repository:api"),
        new CanonicalId("#container:shop/web"),
        new CanonicalId("#container:shop/api"),
        new Span("web/src/client.ts", 4, 4),
        new CanonicalId("#repository:billing"),
        new CanonicalId("#container:shop/billing"));
  }

  List<Edge> owns() {
    return List.of(
        new Edge(webRepository, EdgeKind.OWNS, web, at, "", ""),
        new Edge(apiRepository, EdgeKind.OWNS, api, at, "", ""));
  }

  List<Edge> withBilling() {
    return List.of(
        owns().getFirst(),
        owns().getLast(),
        new Edge(billingRepository, EdgeKind.OWNS, billing, at, "", ""));
  }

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
        owns(),
        List.of(
            new Calls.Surface(
                webRepository, Set.of(), List.of(new Calls.Call(call, at)), List.of(), Set.of()),
            new Calls.Surface(apiRepository, served, List.of(), List.of(), Set.of())));
  }
}
