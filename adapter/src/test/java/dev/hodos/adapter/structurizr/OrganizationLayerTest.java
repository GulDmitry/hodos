package dev.hodos.adapter.structurizr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OrganizationLayerTest {

  @Test
  void modelWithMountedContainerJoinsItsRepositoryAndKeepsItsKinds(@TempDir Path root)
      throws IOException {
    Files.writeString(
        root.resolve("workspace.json"),
        """
        {"model": {"softwareSystems": [{"id": "1", "name": "Shop", "containers": [
          {"id": "2", "name": "Api"}
        ]}]}}
        """);

    OrganizationLayer layer =
        new TestOrganizationBuilder(root).model("workspace.json").mounting("Shop/Api").build();

    assertThat(layer.kinds())
        .contains(NodeKind.REPOSITORY, NodeKind.CONTEXT, NodeKind.SYSTEM, NodeKind.CONTAINER);
    assertThat(layer.facts().nodes())
        .extracting(Node::kind)
        .contains(NodeKind.SYSTEM, NodeKind.CONTAINER, NodeKind.REPOSITORY);
    assertThat(layer.facts().edges()).isNotEmpty();
    assertThat(layer.named("Shop/Api")).isPresent();
    assertThat(layer.named("Shop/Nothing")).isEmpty();
    assertThat(layer.ownership()).isSameAs(layer.ownership());
  }

  @Test
  void treeWithoutModelDeclaresNoKind() {
    OrganizationLayer layer = new TestOrganizationBuilder(Path.of(".")).build();

    assertThat(layer.kinds()).isEmpty();
  }

  @Test
  void modelNamingNoFileIsRefusedWithItsName(@TempDir Path root) {
    assertThatThrownBy(() -> new TestOrganizationBuilder(root).model("missing.json").build())
        .isInstanceOf(ConfigurationException.class)
        .hasMessageContaining("missing.json");
  }

  @Test
  void modelThatIsNoJsonGivesItsParseErrorAndNoOwnershipNodes(@TempDir Path root)
      throws IOException {
    Files.writeString(root.resolve("workspace.json"), "{ not json");

    Graph facts =
        new TestOrganizationBuilder(root)
            .model("workspace.json")
            .mounting("Shop/Api")
            .build()
            .facts();

    assertThat(facts.diagnostics()).isNotEmpty();
    assertThat(facts.nodes()).extracting(Node::kind).doesNotContain(NodeKind.REPOSITORY);
  }
}
