package dev.hodos.core.org;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CallsTest {

  private final CanonicalId webRepository = new CanonicalId("#repository:web");
  private final CanonicalId apiRepository = new CanonicalId("#repository:api");
  private final CanonicalId web = new CanonicalId("#container:shop/web");
  private final CanonicalId api = new CanonicalId("#container:shop/api");
  private final Span at = new Span("web/src/client.ts", 4, 4);
  private final List<Edge> owns =
      List.of(
          new Edge(webRepository, EdgeKind.OWNS, web, at, "", ""),
          new Edge(apiRepository, EdgeKind.OWNS, api, at, "", ""));

  @Test
  void clientPathMatchingAnotherMountsOperationJoinsTheirContainers() {
    Fragment joined =
        Calls.join(
            owns,
            List.of(
                new Calls.Surface(
                    webRepository,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders/42?full=1", at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    apiRepository,
                    Set.of("GET /orders/{id}", "POST /orders"),
                    List.of(),
                    List.of(),
                    Set.of())));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to, Edge::span)
        .containsExactly(tuple(web, EdgeKind.DEPENDS_ON, api, at));
    assertThat(joined.diagnostics()).isEmpty();
  }

  @Test
  void documentNamingOneSchemaFieldJoinsTheServingContainer() {
    Fragment joined =
        Calls.join(
            owns,
            List.of(
                new Calls.Surface(
                    webRepository,
                    Set.of(),
                    List.of(new Calls.Call("Query.orders", at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    apiRepository, Set.of("Query.orders"), List.of(), List.of(), Set.of())));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to)
        .containsExactly(tuple(web, EdgeKind.DEPENDS_ON, api));
  }

  @Test
  void publishedQueueJoinsItsListenersContainer() {
    Fragment joined =
        Calls.join(
            owns,
            List.of(
                new Calls.Surface(
                    apiRepository,
                    Set.of(),
                    List.of(),
                    List.of(new Calls.Call("orders.placed", at)),
                    Set.of()),
                new Calls.Surface(
                    webRepository,
                    Set.of(),
                    List.of(),
                    List.of(),
                    Set.of("orders.placed", "refunds"))));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to)
        .containsExactly(tuple(web, EdgeKind.CONSUMES, api));
  }

  @Test
  void pathMatchingTwoOperationsGivesNoEdgeAndOneDiagnostic() {
    Fragment joined =
        Calls.join(
            owns,
            List.of(
                new Calls.Surface(
                    webRepository,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders/new", at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    apiRepository,
                    Set.of("GET /orders/{id}", "GET /orders/{kind}"),
                    List.of(),
                    List.of(),
                    Set.of())));

    assertThat(joined.edges()).isEmpty();
    assertThat(joined.diagnostics())
        .extracting(Diagnostic::code, Diagnostic::subject, Diagnostic::spans)
        .containsExactly(tuple("ambiguous-call", "GET /orders/new", List.of(at)));
  }

  @Test
  void repositoryOwningTwoContainersJoinsNothingAndGivesOneDiagnostic() {
    List<Edge> shared =
        List.of(
            owns.getFirst(),
            new Edge(
                webRepository, EdgeKind.OWNS, new CanonicalId("#container:shop/admin"), at, "", ""),
            owns.getLast());

    Fragment joined =
        Calls.join(
            shared,
            List.of(
                new Calls.Surface(
                    webRepository,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders", at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    apiRepository, Set.of("GET /orders"), List.of(), List.of(), Set.of())));

    assertThat(joined.edges()).isEmpty();
    assertThat(joined.diagnostics())
        .extracting(Diagnostic::code, Diagnostic::subject)
        .containsExactly(tuple("ambiguous-owner", "#repository:web"));
  }
}
