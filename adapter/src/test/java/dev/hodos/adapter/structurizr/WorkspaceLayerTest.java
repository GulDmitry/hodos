package dev.hodos.adapter.structurizr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import org.junit.jupiter.api.Test;

class WorkspaceLayerTest {

  @Test
  void containerOfSystemIsItsPartAndCarriesItsTechnology() {
    Graph facts =
        TestWorkspaceBuilder.facts(
            """
            {"model": {"softwareSystems": [{"id": "1", "name": "Shop", "containers": [
              {"id": "2", "name": "Web", "technology": "Angular", "group": "Checkout",
               "components": [{"id": "3", "name": "Cart"}]},
              {"id": "4", "name": "Api", "technology": "Spring Boot"}
            ]}]}}
            """);

    assertThat(facts.nodes())
        .filteredOn(node -> node.kind() == NodeKind.CONTAINER)
        .extracting(
            Node::id, node -> node.fields().get("technology"), node -> node.fields().get("group"))
        .containsExactly(
            tuple(new CanonicalId("#container:Shop/Api"), "Spring Boot", null),
            tuple(new CanonicalId("#container:Shop/Web"), "Angular", "Checkout"));
    assertThat(facts.edges())
        .filteredOn(edge -> edge.kind() == EdgeKind.PART_OF)
        .extracting(Edge::from, Edge::to)
        .containsExactlyInAnyOrder(
            tuple(new CanonicalId("#container:Shop/Api"), new CanonicalId("#system:Shop")),
            tuple(new CanonicalId("#container:Shop/Web"), new CanonicalId("#system:Shop")),
            tuple(
                new CanonicalId("#component:Shop/Web/Cart"),
                new CanonicalId("#container:Shop/Web")));
    assertThat(facts.diagnostics()).isEmpty();
  }

  @Test
  void elementWithDescriptionKeepsItAsFieldOfItsNode() {
    Graph facts =
        TestWorkspaceBuilder.facts(
            """
            {"model": {"softwareSystems": [{"id": "1", "name": "Shop", "description": "Sells goods.",
              "containers": [{"id": "2", "name": "Api", "description": "Takes orders.",
                              "technology": "Spring Boot"}]}]}}
            """);

    assertThat(facts.nodes())
        .filteredOn(node -> node.kind() == NodeKind.CONTAINER || node.kind() == NodeKind.SYSTEM)
        .extracting(Node::id, node -> node.fields().get("description"))
        .containsExactlyInAnyOrder(
            tuple(new CanonicalId("#container:Shop/Api"), "Takes orders."),
            tuple(new CanonicalId("#system:Shop"), "Sells goods."));
  }

  @Test
  void containerKeepsItsUrlAndItsProperties() {
    Graph facts =
        TestWorkspaceBuilder.facts(
            """
            {"model": {"softwareSystems": [{"id": "1", "name": "Shop", "containers": [
              {"id": "2", "name": "Web", "url": "https://git.example.org/acme/web.git",
               "properties": {"repository": "git.example.org/acme/web"}}
            ]}]}}
            """);

    assertThat(facts.nodes())
        .filteredOn(node -> node.kind() == NodeKind.CONTAINER)
        .singleElement()
        .satisfies(node ->
            assertThat(node.fields())
                .containsEntry("url", "https://git.example.org/acme/web.git")
                .containsEntry("property.repository", "git.example.org/acme/web"));
  }

  @Test
  void relationshipWithTechnologyIsDependsOnEdgeNamingIt() {
    Graph facts =
        TestWorkspaceBuilder.facts(
            """
            {"model": {"softwareSystems": [{"id": "1", "name": "Shop", "containers": [
              {"id": "2", "name": "Web", "relationships": [
                {"id": "6", "sourceId": "2", "destinationId": "4", "description": "reads orders",
                 "technology": "HTTPS/JSON", "tags": "Relationship,Sync"}]},
              {"id": "4", "name": "Api"}
            ]}]}}
            """);

    assertThat(facts.edges())
        .filteredOn(edge -> edge.kind() == EdgeKind.DEPENDS_ON)
        .singleElement()
        .satisfies(edge -> {
          assertThat(edge.from()).isEqualTo(new CanonicalId("#container:Shop/Web"));
          assertThat(edge.to()).isEqualTo(new CanonicalId("#container:Shop/Api"));
          assertThat(edge.text()).isEqualTo("reads orders");
          assertThat(edge.attributes())
              .containsEntry("technology", "HTTPS/JSON")
              .containsEntry("tags", "Relationship,Sync");
        });
  }

  @Test
  void instanceInAnEnvironmentRunsItsContainer() {
    Graph facts =
        TestWorkspaceBuilder.facts(
            """
            {"model": {"softwareSystems": [{"id": "1", "name": "Shop", "containers": [
              {"id": "4", "name": "Api"}]}],
             "deploymentNodes": [{"id": "7", "name": "Cluster", "environment": "Live", "children": [
              {"id": "8", "name": "Pod", "environment": "Live",
               "containerInstances": [{"id": "9", "containerId": "4"}]}]}]}}
            """);

    assertThat(facts.edges())
        .filteredOn(edge -> edge.kind() == EdgeKind.RUNS)
        .extracting(Edge::from, Edge::to)
        .containsExactly(
            tuple(
                new CanonicalId("#instance:Live/Cluster/Pod/Shop/Api"),
                new CanonicalId("#container:Shop/Api")));
  }

  @Test
  void exportNamingAnElementTwiceIsParseError() {
    Graph facts =
        TestWorkspaceBuilder.facts(
            """
            {"model": {"softwareSystems": [
              {"id": "1", "name": "Shop"},
              {"id": "2", "name": "Shop"}
            ]}}
            """);

    assertThat(facts.diagnostics())
        .extracting(Diagnostic::code, Diagnostic::subject)
        .containsExactly(tuple("parse-error", "the export names system `Shop` twice"));
    assertThat(facts.nodes()).hasSize(1);
  }

  @Test
  void externalSystemKeepsItsTag() {
    Graph facts =
        TestWorkspaceBuilder.facts(
            """
            {"model": {"softwareSystems": [
              {"id": "5", "name": "Mailer", "tags": "Element,Software System,External"}
            ]}}
            """);

    assertThat(facts.nodes())
        .singleElement()
        .satisfies(node -> {
          assertThat(node.kind()).isEqualTo(NodeKind.SYSTEM);
          assertThat(node.fields().get("tags")).contains("External");
        });
  }

  @Test
  void exportThatIsNoJsonIsParseErrorNamingItsFile() {
    Graph facts = TestWorkspaceBuilder.facts("{\"model\": ");

    assertThat(facts.diagnostics())
        .singleElement()
        .satisfies(diagnostic -> {
          assertThat(diagnostic.code()).isEqualTo("parse-error");
          assertThat(diagnostic.spans().getFirst().file()).isEqualTo("model/workspace.json");
        });
  }

  @Test
  void exportRepeatingOneKeyIsParseErrorNamingTheKey() {
    Graph facts = TestWorkspaceBuilder.facts("{\"model\": {}, \"model\": {}}");

    assertThat(facts.diagnostics())
        .singleElement()
        .satisfies(diagnostic -> {
          assertThat(diagnostic.code()).isEqualTo("parse-error");
          assertThat(diagnostic.subject()).contains("Duplicate").contains("model");
        });
  }
}
