package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.appindex.AppIndex;
import dev.hodos.core.appindex.AppIndexCompiler;
import dev.hodos.core.appindex.Binding;
import dev.hodos.core.appindex.Card;
import dev.hodos.core.appindex.Effect;
import dev.hodos.core.appindex.Effects;
import dev.hodos.core.appindex.Step;
import dev.hodos.core.config.AppIndexSettings;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class AppIndexGateTest {

  private final AppIndexCompiler compiler =
      new AppIndexCompiler(new Effects(AppIndexSettings.defaults()));

  private final Graph graph =
      new TestLayerBuilder()
          .node(
              new Node(
                  new CanonicalId("shop#requirement:an-order-is-placed"),
                  NodeKind.REQUIREMENT,
                  "spec",
                  new Span("specs/shop/spec.md", 3, 9),
                  new TreeMap<>(Map.of("title", "An order is placed"))))
          .node("#operation:POST /orders", NodeKind.OPERATION)
          .specifies(
              "shop#requirement:an-order-is-placed",
              new Span("specs/shop/spec.md", 4, 4),
              "#operation:POST /orders",
              "POST /orders")
          .build();

  @Test
  void storedStepNamingTheRemovedOperationIsReportedWithItsCard() {
    GateResult result =
        new AppIndexGate(
                new FakeAppIndexStore(
                    Optional.of(
                        new AppIndex(
                            List.of(
                                new Card(
                                    "shop#requirement:an-order-is-placed",
                                    "An order is placed",
                                    List.of(),
                                    List.of(
                                        new Step(
                                            Binding.OPERATION,
                                            "#operation:DELETE /orders/{id}",
                                            "DELETE /orders/{id}",
                                            Optional.empty(),
                                            Optional.empty(),
                                            Effect.WRITE,
                                            "",
                                            "")),
                                    List.of()))))),
                compiler,
                "app-index/app-index.json")
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(result.findings())
        .contains(
            new Finding(
                "app-index",
                "app-index/app-index.json",
                1,
                "card `"
                    + "shop#requirement:an-order-is-placed"
                    + "` names `#operation:DELETE /orders/{id}`, which the tree no longer holds"));
  }

  @Test
  void storedStepNamingTheRemovedRouteIsReportedWithItsCard() {
    GateResult result =
        new AppIndexGate(
                new FakeAppIndexStore(
                    Optional.of(
                        new AppIndex(
                            List.of(
                                new Card(
                                    "shop#requirement:an-order-is-placed",
                                    "An order is placed",
                                    List.of(),
                                    List.of(
                                        new Step(
                                            Binding.ROUTE,
                                            "#ui-state:cart-empty",
                                            "/cart",
                                            Optional.empty(),
                                            Optional.empty(),
                                            Effect.WRITE,
                                            "",
                                            "")),
                                    List.of()))))),
                compiler,
                "app-index/app-index.json")
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(result.findings())
        .extracting(Finding::message)
        .contains(
            "card `"
                + "shop#requirement:an-order-is-placed"
                + "` names `#ui-state:cart-empty`, which the tree no longer holds");
  }

  @Test
  void storedCardNamingTheRemovedStateIsReported() {
    GateResult result =
        new AppIndexGate(
                new FakeAppIndexStore(
                    Optional.of(
                        new AppIndex(
                            List.of(
                                new Card(
                                    "shop#requirement:an-order-is-placed",
                                    "An order is placed",
                                    List.of(),
                                    List.of(
                                        new Step(
                                            Binding.OPERATION,
                                            "#operation:POST /orders",
                                            "POST /orders",
                                            Optional.empty(),
                                            Optional.empty(),
                                            Effect.WRITE,
                                            "",
                                            "")),
                                    List.of("states.md#state:placed")))))),
                compiler,
                "app-index/app-index.json")
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(result.findings())
        .extracting(Finding::message)
        .contains(
            "card `"
                + "shop#requirement:an-order-is-placed"
                + "` names `states.md#state:placed`, which the tree no longer holds");
  }

  @Test
  void cardWhoseRequirementChangedIsReportedStale() {
    Card now = compiler.compile(graph).cards().getFirst();

    GateResult unchanged =
        new AppIndexGate(
                new FakeAppIndexStore(Optional.of(new AppIndex(List.of(now)))),
                compiler,
                "app-index/app-index.json")
            .run(new FakeSpecTree(graph, Set.of()));
    GateResult changed =
        new AppIndexGate(
                new FakeAppIndexStore(
                    Optional.of(
                        new AppIndex(
                            List.of(
                                new Card(
                                    "shop#requirement:an-order-is-placed",
                                    "An order was placed",
                                    List.of(),
                                    now.steps(),
                                    List.of()))))),
                compiler,
                "app-index/app-index.json")
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(unchanged.findings()).isEmpty();
    assertThat(changed.findings())
        .extracting(Finding::message)
        .containsExactly(
            "card `"
                + "shop#requirement:an-order-is-placed"
                + "` is stale: its requirement changed; run hodos app-index");
  }

  @Test
  void storedFileThatIsNoAppIndexGivesOneFindingNamingIt() {
    GateResult result =
        new AppIndexGate(new FakeUnreadableAppIndexStore(), compiler, "app-index/app-index.json")
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(result.findings())
        .containsExactly(
            new Finding(
                "app-index",
                "app-index/app-index.json",
                1,
                "the stored file is no app index; run hodos app-index to write it again"));
    assertThat(result.notices()).isEmpty();
  }

  @Test
  void treeWithNoStoredAppIndexGivesOneNoticeAndNoFinding() {
    GateResult result =
        new AppIndexGate(
                new FakeAppIndexStore(Optional.empty()), compiler, "app-index/app-index.json")
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(result.findings()).isEmpty();
    assertThat(result.notices())
        .containsExactly(
            "no app index is stored at `" + "app-index/app-index.json" + "`, so none was checked");
  }

  @Test
  void storedStepNamingTheRemovedScreenIsReportedWithItsCard() {
    GateResult result =
        new AppIndexGate(
                new FakeAppIndexStore(
                    Optional.of(
                        new AppIndex(
                            List.of(
                                new Card(
                                    "shop#requirement:an-order-is-placed",
                                    "An order is placed",
                                    List.of(),
                                    List.of(
                                        new Step(
                                            Binding.OPERATION,
                                            "#operation:POST /orders",
                                            "POST /orders",
                                            Optional.of("#ui-screen:checkout"),
                                            Optional.empty(),
                                            Effect.WRITE,
                                            "",
                                            "")),
                                    List.of()))))),
                compiler,
                "app-index/app-index.json")
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(result.findings())
        .extracting(Finding::message)
        .contains(
            "card `"
                + "shop#requirement:an-order-is-placed"
                + "` names `#ui-screen:checkout`, which the tree no longer holds");
  }

  @Test
  void storedCardWhoseRequirementIsGoneAndCompiledCardNotStoredAreReported() {
    GateResult result =
        new AppIndexGate(
                new FakeAppIndexStore(
                    Optional.of(
                        new AppIndex(
                            List.of(
                                new Card(
                                    "shop#requirement:removed",
                                    "Removed",
                                    List.of(),
                                    List.of(),
                                    List.of()))))),
                compiler,
                "app-index/app-index.json")
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(result.findings())
        .extracting(Finding::message)
        .containsExactlyInAnyOrder(
            "card `shop#requirement:removed` is gone from the tree",
            "card `"
                + "shop#requirement:an-order-is-placed"
                + "` is missing from the stored app index");
  }

  @Test
  void theGateIsNamedAppIndex() {
    assertThat(
            new AppIndexGate(
                    new FakeAppIndexStore(Optional.empty()), compiler, "app-index/app-index.json")
                .id())
        .isEqualTo("app-index");
  }
}
