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

  private final CanonicalId WEB_REPOSITORY = new CanonicalId("#repository:web");
  private final CanonicalId API_REPOSITORY = new CanonicalId("#repository:api");
  private final CanonicalId WEB = new CanonicalId("#container:shop/web");
  private final CanonicalId API = new CanonicalId("#container:shop/api");
  private final Span AT = new Span("web/src/client.ts", 4, 4);
  private final List<Edge> OWNS =
      List.of(
          new Edge(WEB_REPOSITORY, EdgeKind.OWNS, WEB, AT, "", ""),
          new Edge(API_REPOSITORY, EdgeKind.OWNS, API, AT, "", ""));

  @Test
  void clientPathMatchingAnotherMountsOperationJoinsTheirContainers() {
    Fragment joined =
        Calls.join(
            OWNS,
            List.of(
                new Calls.Surface(
                    WEB_REPOSITORY,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders/42?full=1", AT)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    API_REPOSITORY,
                    Set.of("GET /orders/{id}", "POST /orders"),
                    List.of(),
                    List.of(),
                    Set.of())));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to, Edge::span)
        .containsExactly(tuple(WEB, EdgeKind.DEPENDS_ON, API, AT));
    assertThat(joined.diagnostics()).isEmpty();
  }

  @Test
  void documentNamingASchemaFieldJoinsTheServingContainer() {
    Fragment joined =
        Calls.join(
            OWNS,
            List.of(
                new Calls.Surface(
                    WEB_REPOSITORY,
                    Set.of(),
                    List.of(new Calls.Call("Query.orders", AT)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    API_REPOSITORY, Set.of("Query.orders"), List.of(), List.of(), Set.of())));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to)
        .containsExactly(tuple(WEB, EdgeKind.DEPENDS_ON, API));
  }

  @Test
  void publishedQueueJoinsItsListenersContainer() {
    Fragment joined =
        Calls.join(
            OWNS,
            List.of(
                new Calls.Surface(
                    API_REPOSITORY,
                    Set.of(),
                    List.of(),
                    List.of(new Calls.Call("orders.placed", AT)),
                    Set.of()),
                new Calls.Surface(
                    WEB_REPOSITORY,
                    Set.of(),
                    List.of(),
                    List.of(),
                    Set.of("orders.placed", "refunds"))));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to)
        .containsExactly(tuple(WEB, EdgeKind.CONSUMES, API));
  }

  @Test
  void pathMatchingTwoOperationsGivesNoEdgeAndOneDiagnostic() {
    Fragment joined =
        Calls.join(
            OWNS,
            List.of(
                new Calls.Surface(
                    WEB_REPOSITORY,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders/new", AT)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    API_REPOSITORY,
                    Set.of("GET /orders/{id}", "GET /orders/{kind}"),
                    List.of(),
                    List.of(),
                    Set.of())));

    assertThat(joined.edges()).isEmpty();
    assertThat(joined.diagnostics())
        .extracting(Diagnostic::code, Diagnostic::subject, Diagnostic::spans)
        .containsExactly(tuple("ambiguous-call", "GET /orders/new", List.of(AT)));
  }

  @Test
  void repositoryOwningTwoContainersJoinsNothingAndGivesOneDiagnostic() {
    List<Edge> owns =
        List.of(
            OWNS.getFirst(),
            new Edge(
                WEB_REPOSITORY,
                EdgeKind.OWNS,
                new CanonicalId("#container:shop/admin"),
                AT,
                "",
                ""),
            OWNS.getLast());

    Fragment joined =
        Calls.join(
            owns,
            List.of(
                new Calls.Surface(
                    WEB_REPOSITORY,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders", AT)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    API_REPOSITORY, Set.of("GET /orders"), List.of(), List.of(), Set.of())));

    assertThat(joined.edges()).isEmpty();
    assertThat(joined.diagnostics())
        .extracting(Diagnostic::code, Diagnostic::subject)
        .containsExactly(tuple("ambiguous-owner", "#repository:web"));
  }
}
