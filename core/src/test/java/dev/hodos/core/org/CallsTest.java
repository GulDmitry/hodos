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

  private final TestCallsBuilder shop = new TestCallsBuilder();

  @Test
  void documentNamingOneSchemaFieldJoinsTheServingContainer() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(new Calls.Call("Query.orders", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository, Set.of("Query.orders"), List.of(), List.of(), Set.of())));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to)
        .containsExactly(tuple(shop.web, EdgeKind.DEPENDS_ON, shop.api));
  }

  @Test
  void publishedQueueJoinsItsListenersContainer() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.apiRepository,
                    Set.of(),
                    List.of(),
                    List.of(new Calls.Call("orders.placed", shop.at)),
                    Set.of()),
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(),
                    List.of(),
                    Set.of("orders.placed", "refunds"))));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to)
        .containsExactly(tuple(shop.web, EdgeKind.CONSUMES, shop.api));
  }

  @Test
  void repositoryOwningTwoContainersJoinsNothingAndGivesOneDiagnostic() {
    List<Edge> shared =
        List.of(
            shop.owns.getFirst(),
            new Edge(
                shop.webRepository,
                EdgeKind.OWNS,
                new CanonicalId("#container:shop/admin"),
                shop.at,
                "",
                ""),
            shop.owns.getLast());

    Fragment joined = new TestCallsBuilder().webCallingOrders(shared);

    assertThat(joined.edges()).isEmpty();
    assertThat(joined.diagnostics())
        .extracting(Diagnostic::code, Diagnostic::subject)
        .containsExactly(tuple("ambiguous-owner", "#repository:web"));
  }

  @Test
  void queueNobodyListensToJoinsNoContainer() {
    Fragment joined =
        Calls.join(
            shop.withBilling,
            List.of(
                new Calls.Surface(
                    shop.apiRepository,
                    Set.of(),
                    List.of(),
                    List.of(new Calls.Call("orders.placed", shop.at)),
                    Set.of()),
                new Calls.Surface(
                    shop.billingRepository, Set.of(), List.of(), List.of(), Set.of("refunds")),
                new Calls.Surface(
                    shop.webRepository, Set.of(), List.of(), List.of(), Set.of("orders.placed"))));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to)
        .containsExactly(tuple(shop.web, EdgeKind.CONSUMES, shop.api));
  }

  @Test
  void ownerDiagnosticPointsAtTheOwnsEdgeOfTheAmbiguousRepository() {
    Span apiOwns = new Span("api/hodos.yml", 1, 1);
    Span webOwns = new Span("web/hodos.yml", 2, 2);
    List<Edge> shared =
        List.of(
            new Edge(shop.apiRepository, EdgeKind.OWNS, shop.api, apiOwns, "", ""),
            new Edge(shop.webRepository, EdgeKind.OWNS, shop.web, webOwns, "", ""),
            new Edge(
                shop.webRepository,
                EdgeKind.OWNS,
                new CanonicalId("#container:shop/admin"),
                shop.at,
                "",
                ""));

    Fragment joined =
        Calls.join(
            shared,
            List.of(
                new Calls.Surface(shop.webRepository, Set.of(), List.of(), List.of(), Set.of())));

    assertThat(joined.diagnostics())
        .extracting(Diagnostic::code, Diagnostic::spans)
        .containsExactly(tuple("ambiguous-owner", List.of(webOwns)));
  }

  @Test
  void edgeOfAnotherKindFromTheRepositoryIsNoOwner() {
    List<Edge> mixed =
        List.of(
            shop.owns.getFirst(),
            shop.owns.getLast(),
            new Edge(shop.webRepository, EdgeKind.DEPENDS_ON, shop.api, shop.at, "", ""));

    Fragment joined = new TestCallsBuilder().webCallingOrders(mixed);

    assertThat(joined.diagnostics()).isEmpty();
    assertThat(joined.edges()).hasSize(1);
  }

  @Test
  void schemaFieldNamedAmongSeveralJoinsTheOneServingIt() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(new Calls.Call("Query.orders", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository,
                    Set.of("Query.orders", "Query.refunds"),
                    List.of(),
                    List.of(),
                    Set.of())));

    assertThat(joined.diagnostics()).isEmpty();
    assertThat(joined.edges()).hasSize(1);
  }

  @Test
  void clientPathMatchingAnotherMountsOperationJoinsTheirContainers() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders/42?full=1", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository,
                    Set.of("GET /orders/{id}", "POST /orders"),
                    List.of(),
                    List.of(),
                    Set.of())));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to, Edge::span)
        .containsExactly(tuple(shop.web, EdgeKind.DEPENDS_ON, shop.api, shop.at));
    assertThat(joined.diagnostics()).isEmpty();
  }

  @Test
  void pathMatchingTwoOperationsGivesNoEdgeAndOneDiagnostic() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders/new", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository,
                    Set.of("GET /orders/{id}", "GET /orders/{kind}"),
                    List.of(),
                    List.of(),
                    Set.of())));

    assertThat(joined.edges()).isEmpty();
    assertThat(joined.diagnostics())
        .extracting(Diagnostic::code, Diagnostic::subject, Diagnostic::spans)
        .containsExactly(tuple("ambiguous-call", "GET /orders/new", List.of(shop.at)));
  }

  @Test
  void requestServedByItsOwnRepositoryTooJoinsTheOtherRepositoryAndGivesNoDiagnostic() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of("GET /orders"),
                    List.of(new Calls.Call("GET /orders", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository, Set.of("GET /orders"), List.of(), List.of(), Set.of())));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to)
        .containsExactly(tuple(shop.web, EdgeKind.DEPENDS_ON, shop.api));
    assertThat(joined.diagnostics()).isEmpty();
  }

  @Test
  void requestEqualInShapeToOneOperationJoinsOnlyItsContainer() {
    Fragment joined =
        Calls.join(
            shop.withBilling,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders/new", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository, Set.of("GET /orders/{id}"), List.of(), List.of(), Set.of()),
                new Calls.Surface(
                    shop.billingRepository,
                    Set.of("GET /orders/new"),
                    List.of(),
                    List.of(),
                    Set.of())));

    assertThat(joined.diagnostics()).isEmpty();
    assertThat(joined.edges())
        .extracting(Edge::from, Edge::to)
        .containsExactly(tuple(shop.web, shop.billing));
  }

  @Test
  void pathOfAnotherDepthJoinsNothing() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository,
                    Set.of("GET /orders/{id}"),
                    List.of(),
                    List.of(),
                    Set.of())));

    assertThat(joined.edges()).isEmpty();
  }

  @Test
  void literalSegmentOfAnotherNameJoinsNothing() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders/42", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository,
                    Set.of("GET /refunds/{id}"),
                    List.of(),
                    List.of(),
                    Set.of())));

    assertThat(joined.edges()).isEmpty();
  }

  @Test
  void parameterInTheRequestMatchesOneLiteralSegmentOfTheOperation() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(new Calls.Call("GET /orders/:id/lines", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository,
                    Set.of("GET /orders/new/lines"),
                    List.of(),
                    List.of(),
                    Set.of())));

    assertThat(joined.edges()).hasSize(1);
  }

  @Test
  void requestWithOneTrailingSlashMatchesTheOperationWithoutOne() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(
                        new Calls.Call("GET /orders//", shop.at),
                        new Calls.Call("GET /refunds/", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository, Set.of("GET /orders"), List.of(), List.of(), Set.of())));

    assertThat(joined.edges()).hasSize(1);
  }

  @Test
  void methodOfAnotherNameJoinsNothing() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(new Calls.Call("get /orders", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository, Set.of("POST /orders"), List.of(), List.of(), Set.of())));

    assertThat(joined.edges()).isEmpty();
  }

  @Test
  void methodIsCaseInsensitive() {
    Fragment joined =
        Calls.join(
            shop.owns,
            List.of(
                new Calls.Surface(
                    shop.webRepository,
                    Set.of(),
                    List.of(new Calls.Call("get /orders", shop.at)),
                    List.of(),
                    Set.of()),
                new Calls.Surface(
                    shop.apiRepository, Set.of("GET /orders"), List.of(), List.of(), Set.of())));

    assertThat(joined.edges()).hasSize(1);
  }
}
