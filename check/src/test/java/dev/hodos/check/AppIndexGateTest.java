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

  private static final String FILE = "app-index/app-index.json";
  private static final String CARD = "shop#requirement:an-order-is-placed";

  private final AppIndexCompiler compiler =
      new AppIndexCompiler(new Effects(AppIndexSettings.defaults()));

  private final Graph graph =
      new TestLayerBuilder()
          .node(
              new Node(
                  new CanonicalId(CARD),
                  NodeKind.REQUIREMENT,
                  "spec",
                  new Span("specs/shop/spec.md", 3, 9),
                  new TreeMap<>(Map.of("title", "An order is placed"))))
          .node("#operation:POST /orders", NodeKind.OPERATION)
          .specifies(
              CARD, new Span("specs/shop/spec.md", 4, 4), "#operation:POST /orders", "POST /orders")
          .build();

  @Test
  void storedStepNamingARemovedOperationIsReportedWithItsCard() {
    GateResult result =
        new AppIndexGate(
                new FakeAppIndexStore(
                    Optional.of(
                        new AppIndex(
                            List.of(
                                new Card(
                                    CARD,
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
                FILE)
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(result.findings())
        .contains(
            new Finding(
                "app-index",
                FILE,
                1,
                "card `"
                    + CARD
                    + "` names `#operation:DELETE /orders/{id}`, which the tree no longer holds"));
  }

  @Test
  void storedStepNamingARemovedRouteIsReportedWithItsCard() {
    GateResult result =
        new AppIndexGate(
                new FakeAppIndexStore(
                    Optional.of(
                        new AppIndex(
                            List.of(
                                new Card(
                                    CARD,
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
                FILE)
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(result.findings())
        .extracting(Finding::message)
        .contains(
            "card `" + CARD + "` names `#ui-state:cart-empty`, which the tree no longer holds");
  }

  @Test
  void storedCardNamingARemovedStateIsReported() {
    GateResult result =
        new AppIndexGate(
                new FakeAppIndexStore(
                    Optional.of(
                        new AppIndex(
                            List.of(
                                new Card(
                                    CARD,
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
                FILE)
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(result.findings())
        .extracting(Finding::message)
        .contains(
            "card `" + CARD + "` names `states.md#state:placed`, which the tree no longer holds");
  }

  @Test
  void cardWhoseRequirementChangedIsReportedStale() {
    Card now = compiler.compile(graph).cards().getFirst();

    GateResult unchanged =
        new AppIndexGate(
                new FakeAppIndexStore(Optional.of(new AppIndex(List.of(now)))), compiler, FILE)
            .run(new FakeSpecTree(graph, Set.of()));
    GateResult changed =
        new AppIndexGate(
                new FakeAppIndexStore(
                    Optional.of(
                        new AppIndex(
                            List.of(
                                new Card(
                                    CARD,
                                    "An order was placed",
                                    List.of(),
                                    now.steps(),
                                    List.of()))))),
                compiler,
                FILE)
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(unchanged.findings()).isEmpty();
    assertThat(changed.findings())
        .extracting(Finding::message)
        .containsExactly(
            "card `" + CARD + "` is stale: its requirement changed; run hodos app-index");
  }

  @Test
  void treeWithNoStoredAppIndexGivesOneNoticeAndNoFinding() {
    GateResult result =
        new AppIndexGate(new FakeAppIndexStore(Optional.empty()), compiler, FILE)
            .run(new FakeSpecTree(graph, Set.of()));

    assertThat(result.findings()).isEmpty();
    assertThat(result.notices())
        .containsExactly("no app index is stored at `" + FILE + "`, so none was checked");
  }
}
