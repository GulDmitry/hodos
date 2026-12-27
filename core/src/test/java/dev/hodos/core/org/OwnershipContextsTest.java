package dev.hodos.core.org;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OwnershipContextsTest {

  private final TestArchitectureBuilder architecture = new TestArchitectureBuilder();

  @Test
  void componentOfOneContainerIsOneContext() {
    Node web = architecture.container("shop/web", Map.of());
    Fragment joined = architecture.joinedWithCartOf(web);

    assertThat(joined.nodes())
        .extracting(Node::id, Node::kind)
        .containsExactly(tuple(new CanonicalId("#context:cart"), NodeKind.CONTEXT));
    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to)
        .containsExactly(tuple(web.id(), EdgeKind.PART_OF, new CanonicalId("#context:cart")));
  }

  @Test
  void containerOfNoGroupOrComponentIsPartOfTheContextOrgContextsListsIt() {
    Node web = architecture.container("shop/web", Map.of());
    Context ordering = new Context("ordering", Store.BUSINESS, List.of("web", "billing-*"));

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(web), List.of(), List.of()), List.of(), List.of(ordering)))
            .join();

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::to)
        .containsExactly(tuple(web.id(), new CanonicalId("#context:ordering")));
  }

  @Test
  void containerOfOneGroupIsPartOfTheContextTheGroupNames() {
    Node web = architecture.container("shop/web", Map.of("group", "checkout"));

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(web), List.of(), List.of()), List.of(), List.of()))
            .join();

    assertThat(joined.nodes())
        .extracting(Node::id)
        .containsExactly(new CanonicalId("#context:checkout"));
  }

  @Test
  void componentOfOneContainerIsNoContextOfAnother() {
    Node web = architecture.container("shop/web", Map.of());
    Node api = architecture.container("shop/api", Map.of());
    Fragment joined = architecture.joinedWithCartOf(web, api);

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind)
        .containsExactly(tuple(web.id(), EdgeKind.PART_OF));
  }

  @Test
  void containerNoGlobOfOneContextMatchesIsPartOfNoContext() {
    Node web = architecture.container("shop/web", Map.of());
    Context billing = new Context("billing", Store.BUSINESS, List.of("billing-*", "api"));

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(web), List.of(), List.of()), List.of(), List.of(billing)))
            .join();

    assertThat(joined.edges()).isEmpty();
    assertThat(joined.nodes()).isEmpty();
  }

  @Test
  void containerWhosePathOneGlobMatchesInFullIsPartOfItsContext() {
    Node web = architecture.container("shop/web", Map.of());
    Context shop = new Context("storefront", Store.BUSINESS, List.of("shop/*"));

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(web), List.of(), List.of()), List.of(), List.of(shop)))
            .join();

    assertThat(joined.edges())
        .extracting(Edge::to)
        .containsExactly(new CanonicalId("#context:storefront"));
  }
}
