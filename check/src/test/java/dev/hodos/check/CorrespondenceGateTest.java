package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.org.Context;
import dev.hodos.core.org.Store;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CorrespondenceGateTest {

  private final CorrespondenceGate gate = new CorrespondenceGate(List.of());

  @Test
  void containerHoldingCodeWithNoMountIsReported() {
    FakeSpecTree tree =
        tree(new TestOrgGraphBuilder().container("shop-api", "Api", "Checkout").unowned("Web", ""));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "correspondence",
                "model/workspace.json",
                5,
                "container `Shop/Web` holds code, and no mount owns it"));
  }

  @Test
  void mountNoContainerOwnsIsReported() {
    FakeSpecTree tree =
        tree(
            new TestOrgGraphBuilder()
                .container("shop-api", "Api", "Checkout")
                .repository("legacy"));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "correspondence",
                "legacy",
                1,
                "mount `legacy` is owned by no container of the model"));
  }

  @Test
  void mountNoContainerOwnsHavingARowGivingItsReasonIsNotReported() {
    FakeSpecTree tree =
        tree(
            new TestOrgGraphBuilder()
                .container("shop-api", "Api", "Checkout")
                .repository("legacy", "kept for reference only"));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void dataStoreContainerWithNoMountIsNotReported() {
    FakeSpecTree tree =
        tree(
            new TestOrgGraphBuilder()
                .container("shop-api", "Api", "Checkout")
                .unowned("Db", "Element,Container,Database"));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void instanceOfARemovedContainerIsReported() {
    FakeSpecTree tree =
        tree(
            new TestOrgGraphBuilder()
                .container("shop-api", "Api", "Checkout")
                .instance("Live/node/Api", "Shop/Api")
                .instance("Live/node/Gone", "Shop/Gone"));

    assertThat(gate.run(tree).findings())
        .extracting(Finding::message)
        .containsExactly("instance `Live/node/Gone` runs no container the model holds");
  }

  @Test
  void contextOwningNothingIsReported() {
    FakeSpecTree tree = tree(new TestOrgGraphBuilder().container("shop-api", "Api", "Checkout"));

    assertThat(
            new CorrespondenceGate(List.of(new Context("billing", Store.BUSINESS, List.of("x*"))))
                .run(tree)
                .findings())
        .extracting(Finding::message)
        .containsExactly("context `billing` owns no container");
  }

  @Test
  void treeWithNoModelGivesOneNoticeAndNoFinding() {
    assertThat(gate.run(tree(new TestOrgGraphBuilder())).notices()).hasSize(1);
    assertThat(gate.run(tree(new TestOrgGraphBuilder())).findings()).isEmpty();
  }

  private static FakeSpecTree tree(TestOrgGraphBuilder graph) {
    return new FakeSpecTree(
        graph.build(), Set.of(), Set.of(NodeKind.CONTAINER), Map.of(), Map.of());
  }
}
