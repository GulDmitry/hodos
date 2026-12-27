package dev.hodos.core.org;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class OwnershipTest {

  private final TestArchitectureBuilder architecture = new TestArchitectureBuilder();

  @Test
  void containerNamingOneMountsRemoteOwnsIt() {
    Node web =
        architecture.container("shop/web", Map.of("url", "https://git.example.org/acme/web.git"));
    Mount mount =
        new Mount(
            "web",
            "../web",
            Optional.empty(),
            Optional.of("git.example.org/acme/web"),
            Optional.empty());

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(web), List.of(), List.of()), List.of(mount), List.of()))
            .join();

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to)
        .containsExactly(tuple(new CanonicalId("#repository:web"), EdgeKind.OWNS, web.id()));
    assertThat(joined.nodes()).extracting(Node::kind).containsExactly(NodeKind.REPOSITORY);
    assertThat(joined.diagnostics()).isEmpty();
  }

  @Test
  void monorepoModuleIsOwnedByTheContainerItsMappingNames() {
    Node billing = architecture.container("shop/billing", Map.of());
    Node cart = architecture.container("shop/cart", Map.of());
    Mount mount =
        new Mount(
            "mono-billing",
            "../mono/billing",
            Optional.of("billing"),
            Optional.empty(),
            Optional.empty());

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(billing, cart), List.of(), List.of()),
                    List.of(mount),
                    List.of()))
            .join();

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::to)
        .containsExactly(tuple(new CanonicalId("#repository:mono-billing"), billing.id()));
    assertThat(joined.diagnostics())
        .containsExactly(
            new Diagnostic("unowned-container", cart.id().value(), List.of(architecture.span())));
  }

  @Test
  void containerWithNoMountGivesNoEdgeAndOneDiagnostic() {
    Node web = architecture.container("shop/web", Map.of());

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(web), List.of(), List.of()), List.of(), List.of()))
            .join();

    assertThat(joined.edges()).isEmpty();
    assertThat(joined.diagnostics())
        .containsExactly(
            new Diagnostic(
                "unowned-container", "#container:shop/web", List.of(architecture.span())));
  }

  @Test
  void componentOfOneContainerIsOneContext() {
    Node web = architecture.container("shop/web", Map.of());
    Node cart =
        new Node(
            new CanonicalId("#component:shop/web/cart"),
            NodeKind.COMPONENT,
            "architecture",
            architecture.span());
    Edge partOf = new Edge(cart.id(), EdgeKind.PART_OF, web.id(), architecture.span(), "", "");

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(web, cart), List.of(partOf), List.of()),
                    List.of(),
                    List.of()))
            .join();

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
  void nodeOfAnotherKindIsNoContainerAndGivesNoDiagnostic() {
    Node cart =
        new Node(
            new CanonicalId("#component:shop/web/cart"),
            NodeKind.COMPONENT,
            "architecture",
            architecture.span());

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(cart), List.of(), List.of()), List.of(), List.of()))
            .join();

    assertThat(joined.diagnostics()).isEmpty();
    assertThat(joined.edges()).isEmpty();
  }

  @Test
  void componentOfOneContainerIsNoContextOfAnother() {
    Node web = architecture.container("shop/web", Map.of());
    Node api = architecture.container("shop/api", Map.of());
    Node cart =
        new Node(
            new CanonicalId("#component:shop/web/cart"),
            NodeKind.COMPONENT,
            "architecture",
            architecture.span());
    Edge partOf = new Edge(cart.id(), EdgeKind.PART_OF, web.id(), architecture.span(), "", "");

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(web, api, cart), List.of(partOf), List.of()),
                    List.of(),
                    List.of()))
            .join();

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

  @Test
  void containerWhosePathIsTheModuleExactlyIsOwnedByItsMount() {
    Node billing = architecture.container("billing", Map.of());
    Mount mount =
        new Mount(
            "mono-billing",
            "../mono/billing",
            Optional.of("billing"),
            Optional.empty(),
            Optional.empty());

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(billing), List.of(), List.of()), List.of(mount), List.of()))
            .join();

    assertThat(joined.edges()).extracting(Edge::to).containsExactly(billing.id());
  }

  @Test
  void mountWithOneReasonCarriesItOnItsRepositoryNode() {
    Mount mount =
        new Mount(
            "legacy",
            "../legacy",
            Optional.empty(),
            Optional.empty(),
            Optional.of("frozen until the move"));

    Fragment joined =
        new Ownership(
                new Organization(
                    new Graph(List.of(), List.of(), List.of()), List.of(mount), List.of()))
            .join();

    assertThat(joined.nodes().getFirst().fields()).containsEntry("reason", "frozen until the move");
  }
}
