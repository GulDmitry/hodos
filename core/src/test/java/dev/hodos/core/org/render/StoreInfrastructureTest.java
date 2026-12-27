package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import org.junit.jupiter.api.Test;

class StoreInfrastructureTest {

  private final TestLimitsBuilder limits = new TestLimitsBuilder();

  @Test
  void containerSummaryHoldsItsDescriptionBesideItsTechnology() {
    Graph graph =
        new TestOrgGraphBuilder()
            .system("Shop", "Api", "Web")
            .described("Shop/Api", "Takes orders.")
            .build();

    Planned planned = new Stores(limits.roomy()).plan(graph);

    assertThat(planned.stores().getFirst().capabilities().getFirst().facts())
        .extracting(Fact::id, Fact::summary)
        .containsExactly(
            tuple("#container:Shop/Api", "Takes orders. (Spring Boot)"),
            tuple("#container:Shop/Web", "Spring Boot"));
  }

  @Test
  void onlyDependsOnAndConsumesEdgesBetweenContainersOfTheSystemAreItsDependencies() {
    Graph graph =
        new TestOrgGraphBuilder()
            .system("Shop", "Api", "Web")
            .system("Other", "X")
            .container("shop-web", "Web", "Checkout")
            .linked("#container:Shop/Web", EdgeKind.DEPENDS_ON, "#container:Shop/Api", "GET /x")
            .linked("#container:Shop/Web", EdgeKind.CONSUMES, "#container:Shop/Api", "")
            .linked("#container:Shop/Web", EdgeKind.PART_OF, "#container:Shop/Api", "")
            .linked("#container:Shop/Web", EdgeKind.DEPENDS_ON, "#context:Checkout", "")
            .linked("#container:Other/X", EdgeKind.DEPENDS_ON, "#container:Shop/Api", "")
            .build();

    Planned planned = new Stores(limits.roomy()).plan(graph);

    assertThat(planned.stores())
        .filteredOn(store -> "infrastructure/shop".equals(store.folder()))
        .singleElement()
        .satisfies(store ->
            assertThat(store.capabilities().getFirst().dependencies())
                .containsExactly(
                    "`#container:Shop/Web` consumes `#container:Shop/Api`",
                    "`#container:Shop/Web` depends on `#container:Shop/Api`: GET /x"));
    assertThat(planned.stores())
        .filteredOn(store -> "infrastructure/other".equals(store.folder()))
        .singleElement()
        .satisfies(store ->
            assertThat(store.capabilities().getFirst().dependencies())
                .containsExactly("`#container:Other/X` depends on `#container:Shop/Api`"));
  }

  @Test
  void dependencyBetweenTwoRepositoriesIsOneBetweenTheContainersTheyOwn() {
    TestOrgGraphBuilder graph =
        new TestOrgGraphBuilder()
            .system("Shop", "Api", "Web")
            .container("shop-api", "Api")
            .container("shop-web", "Web")
            .linked("#repository:shop-web", EdgeKind.DEPENDS_ON, "#repository:shop-api", "");

    assertThat(TestOrgGraphs.dependenciesOf(graph, "infrastructure/shop"))
        .containsExactly("`#container:Shop/Web` depends on `#container:Shop/Api`");
  }

  @Test
  void nodeOfAnotherKindPartOfOneSystemIsNoContainerFactOfIt() {
    Graph graph =
        new TestOrgGraphBuilder()
            .system("Shop", "Api")
            .fact("shop-api", NodeKind.ENTITY, "Order")
            .linked("#entity:Order", EdgeKind.PART_OF, "#system:Shop", "")
            .build();

    Planned planned = new Stores(limits.roomy()).plan(graph);

    assertThat(planned.stores())
        .singleElement()
        .satisfies(store -> assertThat(store.capabilities().getFirst().facts()).hasSize(1));
  }
}
