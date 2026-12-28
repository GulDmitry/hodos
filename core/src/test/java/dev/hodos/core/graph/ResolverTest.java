package dev.hodos.core.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.TreeSet;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import org.junit.jupiter.api.Test;

class ResolverTest {

  @Test
  void bareSectionReferenceBindsInItsOwnFolder() {
    Resolver resolver =
        new Resolver(
            new ScopeGraph(
                List.of(
                    new Scope("", Optional.empty(), true, ""),
                    new Scope("billing", Optional.of(""), true, "Billing"),
                    new Scope("shipping", Optional.of(""), true, "Shipping")),
                List.of(
                    new Declaration(
                        new Node(
                            CanonicalId.namespaced("billing", "section", "7"),
                            NodeKind.SECTION,
                            "spec",
                            new Span("billing/02-orders.md", 3, 9)),
                        "section",
                        ""),
                    new Declaration(
                        new Node(
                            CanonicalId.namespaced("shipping", "section", "7"),
                            NodeKind.SECTION,
                            "spec",
                            new Span("shipping/01-parcels.md", 4, 8)),
                        "section",
                        ""),
                    new Declaration(
                        new Node(
                            CanonicalId.namespaced("billing", "requirement", "7"),
                            NodeKind.REQUIREMENT,
                            "spec",
                            new Span("billing/03-rules.md", 5, 5)),
                        "requirement",
                        ""))));
    Reference reference =
        new Reference(
            new CanonicalId("billing/03-rules.md"),
            EdgeKind.MENTIONS,
            "section",
            "billing",
            Optional.empty(),
            "7",
            new Span("billing/03-rules.md", 12, 12),
            "§7");

    assertThat(resolver.resolve(List.of(reference)))
        .isEqualTo(
            new Fragment(
                List.of(),
                List.of(
                    new Edge(
                        new CanonicalId("billing/03-rules.md"),
                        EdgeKind.MENTIONS,
                        CanonicalId.namespaced("billing", "section", "7"),
                        new Span("billing/03-rules.md", 12, 12),
                        "7",
                        "§7",
                        true,
                        Collections.emptySortedMap())),
                List.of()));
  }

  @Test
  void referenceQualifiedByAnotherFoldersAliasBindsThere() {
    Node shippingSeven =
        new Node(
            CanonicalId.namespaced("shipping", "section", "7"),
            NodeKind.SECTION,
            "spec",
            new Span("shipping/01-parcels.md", 4, 8));
    Resolver resolver =
        new Resolver(
            new ScopeGraph(
                List.of(
                    new Scope("shipping", Optional.of(""), true, "Shipping"),
                    new Scope("billing", Optional.of(""), true, "Billing"),
                    new Scope("", Optional.empty(), true, "")),
                List.of(
                    new Declaration(shippingSeven, "section", ""),
                    new Declaration(
                        new Node(
                            CanonicalId.namespaced("billing", "section", "7"),
                            NodeKind.SECTION,
                            "spec",
                            new Span("billing/02-orders.md", 3, 9)),
                        "section",
                        ""))));
    Reference reference =
        new Reference(
            new CanonicalId("billing/03-rules.md"),
            EdgeKind.MENTIONS,
            "section",
            "billing",
            Optional.of("Shipping"),
            "7",
            new Span("billing/03-rules.md", 12, 12),
            "Shipping §7");

    assertThat(resolver.resolve(reference).bound())
        .containsExactly(new Declaration(shippingSeven, "section", ""));
  }

  @Test
  void referenceQualifiedByFolderDeclaringNothingIsDanglingThoughOthersAreVisible() {
    Resolver resolver =
        new Resolver(
            new ScopeGraph(
                List.of(
                    new Scope("orders", Optional.of(""), true, "Orders"),
                    new Scope("", Optional.empty(), true, ""),
                    new Scope("billing", Optional.of(""), true, "Billing")),
                List.of(
                    new Declaration(
                        new Node(
                            CanonicalId.namespaced("billing", "section", "7"),
                            NodeKind.SECTION,
                            "spec",
                            new Span("billing/02-orders.md", 3, 9)),
                        "section",
                        ""))));
    Reference reference =
        new Reference(
            new CanonicalId("billing/03-rules.md"),
            EdgeKind.MENTIONS,
            "section",
            "billing",
            Optional.of("Orders"),
            "7",
            new Span("billing/03-rules.md", 14, 14),
            "Orders §7");

    assertThat(resolver.resolve(reference).diagnostic())
        .contains(
            new Diagnostic(
                "dangling-reference",
                "Orders 7",
                List.of(new Span("billing/03-rules.md", 14, 14))));
  }

  @Test
  void qualifiedReferenceOutsideTheNamespacesReachIsDangling() {
    ScopeGraph scopes =
        new ScopeGraph(
            List.of(
                new Scope("", Optional.empty(), true, ""),
                new Scope("shipping", Optional.of(""), true, "Shipping"),
                new Scope("billing", Optional.of(""), true, "Billing")),
            List.of(
                new Declaration(
                    new Node(
                        CanonicalId.namespaced("shipping", "term", "parcel"),
                        NodeKind.TERM,
                        "spec",
                        new Span("shipping/glossary.md", 2, 2)),
                    "term",
                    "shipping")));

    assertThat(
            new Resolver(scopes)
                .resolve(
                    new Reference(
                        new CanonicalId("billing/03-rules.md"),
                        EdgeKind.MENTIONS,
                        "term",
                        "billing",
                        Optional.of("Shipping"),
                        "parcel",
                        new Span("billing/03-rules.md", 6, 6),
                        "Shipping parcel"))
                .bound())
        .isEmpty();
  }

  @Test
  void twoDeclarationsAtOneDistanceGiveOneAmbiguousReferenceListingBoth() {
    Resolver resolver =
        new Resolver(
            new ScopeGraph(
                List.of(
                    new Scope("", Optional.empty(), true, ""),
                    new Scope("orders", Optional.of(""), true, "Orders"),
                    new Scope("billing", Optional.of(""), true, "Billing"),
                    new Scope("shipping", Optional.of(""), true, "Shipping")),
                List.of(
                    new Declaration(
                        new Node(
                            CanonicalId.namespaced("shipping", "decision", "D4"),
                            NodeKind.DECISION,
                            "spec",
                            new Span("shipping/05-decisions.md", 2, 6)),
                        "decision",
                        ""),
                    new Declaration(
                        new Node(
                            CanonicalId.namespaced("billing", "decision", "D4"),
                            NodeKind.DECISION,
                            "spec",
                            new Span("billing/05-decisions.md", 2, 6)),
                        "decision",
                        ""))));
    Reference reference =
        new Reference(
            new CanonicalId("orders/01-intake.md"),
            EdgeKind.MENTIONS,
            "decision",
            "orders",
            Optional.empty(),
            "D4",
            new Span("orders/01-intake.md", 9, 9),
            "D4");

    assertThat(resolver.resolve(List.of(reference)).diagnostics())
        .containsExactly(
            new Diagnostic(
                "ambiguous-reference",
                "D4",
                List.of(
                    new Span("orders/01-intake.md", 9, 9),
                    new Span("billing/05-decisions.md", 2, 6),
                    new Span("shipping/05-decisions.md", 2, 6))));
  }

  @Test
  void noVisibleDeclarationGivesOneDanglingReferenceAndKeepsTheEdge() {
    Resolver resolver =
        new Resolver(
            new ScopeGraph(
                List.of(
                    new Scope("", Optional.empty(), true, ""),
                    new Scope("orders", Optional.of(""), true, "Orders")),
                List.of()));
    Reference reference =
        new Reference(
            new CanonicalId("orders/01-intake.md"),
            EdgeKind.MENTIONS,
            "requirement",
            "orders",
            Optional.empty(),
            "R99",
            new Span("orders/01-intake.md", 4, 4),
            "R99");

    assertThat(resolver.resolve(List.of(reference)))
        .isEqualTo(
            new Fragment(
                List.of(),
                List.of(
                    new Edge(
                        new CanonicalId("orders/01-intake.md"),
                        EdgeKind.MENTIONS,
                        CanonicalId.namespaced("orders", "requirement", "R99"),
                        new Span("orders/01-intake.md", 4, 4),
                        "R99",
                        "R99",
                        false,
                        Collections.emptySortedMap())),
                List.of(
                    new Diagnostic(
                        "dangling-reference",
                        "R99",
                        List.of(new Span("orders/01-intake.md", 4, 4))))));
  }

  @Test
  void idOfPrivateScopeMentionedOutsideIsDangling() {
    Resolver resolver =
        new Resolver(
            new ScopeGraph(
                List.of(
                    new Scope("orders/deltas/t.md", Optional.of("orders"), false, "t.md"),
                    new Scope("orders", Optional.of(""), true, "Orders"),
                    new Scope("", Optional.empty(), true, "")),
                List.of(
                    new Declaration(
                        new Node(
                            CanonicalId.namespaced("orders/deltas/t.md", "local", "T3"),
                            NodeKind.TEST,
                            "spec",
                            new Span("orders/deltas/t.md", 7, 7)),
                        "local",
                        "orders"))));
    Reference reference =
        new Reference(
            new CanonicalId("orders/01-intake.md"),
            EdgeKind.MENTIONS,
            "local",
            "orders",
            Optional.empty(),
            "T3",
            new Span("orders/01-intake.md", 6, 6),
            "T3");

    assertThat(resolver.resolve(reference).diagnostic())
        .contains(
            new Diagnostic(
                "dangling-reference", "T3", List.of(new Span("orders/01-intake.md", 6, 6))));
  }

  @Test
  void qualifiedMentionOfPrivateFileIdFromOutsideIsDangling() {
    Resolver resolver =
        new Resolver(
            new ScopeGraph(
                List.of(
                    new Scope("", Optional.empty(), true, ""),
                    new Scope("orders", Optional.of(""), true, "Orders"),
                    new Scope("orders/deltas/t.md", Optional.of("orders"), false, "t.md")),
                List.of(
                    new Declaration(
                        new Node(
                            CanonicalId.namespaced("orders/deltas/t.md", "local", "T3"),
                            NodeKind.TEST,
                            "spec",
                            new Span("orders/deltas/t.md", 7, 7)),
                        "local",
                        "orders"))));
    Reference reference =
        new Reference(
            new CanonicalId("orders/01-intake.md"),
            EdgeKind.MENTIONS,
            "local",
            "orders",
            Optional.of("t.md"),
            "T3",
            new Span("orders/01-intake.md", 8, 8),
            "t.md T3");

    assertThat(resolver.resolve(reference).bound()).isEmpty();
  }

  @Property
  boolean theSameDeclarationsInAnyOrderResolveEqually(@ForAll long seed) {
    List<Scope> scopes =
        List.of(
            new Scope("", Optional.empty(), true, ""),
            new Scope("billing", Optional.of(""), true, "Billing"),
            new Scope("shipping", Optional.of(""), true, "Shipping"),
            new Scope("orders", Optional.of(""), true, "Orders"));
    List<Declaration> declarations =
        List.of(
            new Declaration(
                new Node(
                    CanonicalId.namespaced("billing", "decision", "D4"),
                    NodeKind.DECISION,
                    "spec",
                    new Span("billing/05-decisions.md", 2, 6)),
                "decision",
                ""),
            new Declaration(
                new Node(
                    CanonicalId.namespaced("shipping", "decision", "D4"),
                    NodeKind.DECISION,
                    "spec",
                    new Span("shipping/05-decisions.md", 2, 6)),
                "decision",
                ""),
            new Declaration(
                new Node(
                    CanonicalId.namespaced("orders", "requirement", "D4"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span("orders/03-rules.md", 5, 5)),
                "requirement",
                ""));
    List<Scope> shuffledScopes = new ArrayList<>(scopes);
    List<Declaration> shuffled = new ArrayList<>(declarations);
    Collections.shuffle(shuffledScopes, new Random(seed));
    Collections.shuffle(shuffled, new Random(seed));
    Reference reference =
        new Reference(
            new CanonicalId("orders/01-intake.md"),
            EdgeKind.MENTIONS,
            "decision",
            "orders",
            Optional.empty(),
            "D4",
            new Span("orders/01-intake.md", 9, 9),
            "D4");

    return new Resolver(new ScopeGraph(shuffledScopes, shuffled))
        .resolve(reference)
        .equals(new Resolver(new ScopeGraph(scopes, declarations)).resolve(reference));
  }

  @Property
  boolean
      whenOnePagesMentionsAreResolvedThroughTheLookupThenItsEdgesEqualTheWholeGraphsEdgesOfThatPage(
          @ForAll long seed) {
    Scope root = new Scope("", Optional.empty(), true, "");
    Scope billing = new Scope("billing", Optional.of(""), true, "Billing");
    Scope orders = new Scope("orders", Optional.of(""), true, "Orders");
    Declaration billingFour =
        new Declaration(
            new Node(
                CanonicalId.namespaced("billing", "decision", "D4"),
                NodeKind.DECISION,
                "spec",
                new Span("billing/05-decisions.md", 2, 6)),
            "decision",
            "");
    Declaration ordersFour =
        new Declaration(
            new Node(
                CanonicalId.namespaced("orders", "requirement", "D4"),
                NodeKind.REQUIREMENT,
                "spec",
                new Span("orders/03-rules.md", 5, 5)),
            "requirement",
            "");
    List<PageDeclarations> pages =
        new ArrayList<>(
            List.of(
                new PageDeclarations(
                    List.of(root, billing),
                    List.of(billingFour),
                    new TreeSet<>(List.of(billingFour.node().id().value()))),
                new PageDeclarations(
                    List.of(orders),
                    List.of(ordersFour),
                    new TreeSet<>(List.of(ordersFour.node().id().value())))));
    Collections.shuffle(pages, new Random(seed));
    Reference reference =
        new Reference(
            new CanonicalId("orders/01-intake.md"),
            EdgeKind.MENTIONS,
            "decision",
            "orders",
            Optional.of("Billing"),
            "D4",
            new Span("orders/01-intake.md", 9, 9),
            "Billing D4");
    WatchedDeclarations lookup = new WatchedDeclarations(MemoryDeclarations.of(pages));

    return new Resolver(new ScopeGraph(lookup))
            .resolve(List.of(reference))
            .equals(
                new Resolver(
                        new ScopeGraph(
                            List.of(root, billing, orders), List.of(billingFour, ordersFour)))
                    .resolve(List.of(reference)))
        && WatchedDeclarations.holds(MemoryDeclarations.of(pages), lookup.asked());
  }
}
