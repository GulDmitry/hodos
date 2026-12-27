package dev.hodos.adapter.structurizr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.OrgSettings;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.Mount;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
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
        OrganizationLayer.of(
            root,
            new OrgSettings(
                Optional.of("workspace.json"),
                List.of(),
                List.of(),
                Optional.empty(),
                List.of(),
                List.of()),
            List.of(
                new Mount(
                    "api", "api", Optional.of("Shop/Api"), Optional.empty(), Optional.empty())));

    assertThat(layer.kinds())
        .contains(NodeKind.REPOSITORY, NodeKind.CONTEXT, NodeKind.SYSTEM, NodeKind.CONTAINER);
    assertThat(layer.facts().nodes())
        .extracting(node -> node.kind())
        .contains(NodeKind.SYSTEM, NodeKind.CONTAINER, NodeKind.REPOSITORY);
    assertThat(layer.facts().edges()).isNotEmpty();
    assertThat(layer.named("Shop/Api")).isPresent();
    assertThat(layer.named("Shop/Nothing")).isEmpty();
    assertThat(layer.ownership()).isSameAs(layer.ownership());
  }

  @Test
  void treeWithoutModelDeclaresNoKind() {
    OrganizationLayer layer =
        OrganizationLayer.of(
            Path.of("."),
            new OrgSettings(
                Optional.empty(), List.of(), List.of(), Optional.empty(), List.of(), List.of()),
            List.of());

    assertThat(layer.kinds()).isEmpty();
  }

  @Test
  void modelNamingNoFileIsRefusedWithItsName(@TempDir Path root) {
    assertThatThrownBy(() ->
            OrganizationLayer.of(
                root,
                new OrgSettings(
                    Optional.of("missing.json"),
                    List.of(),
                    List.of(),
                    Optional.empty(),
                    List.of(),
                    List.of()),
                List.of()))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageContaining("missing.json");
  }

  @Test
  void modelThatIsNoJsonGivesItsParseErrorAndNoOwnershipNodes(@TempDir Path root)
      throws IOException {
    Files.writeString(root.resolve("workspace.json"), "{ not json");

    Graph facts =
        OrganizationLayer.of(
                root,
                new OrgSettings(
                    Optional.of("workspace.json"),
                    List.of(),
                    List.of(),
                    Optional.empty(),
                    List.of(),
                    List.of()),
                List.of(
                    new Mount(
                        "api", "api", Optional.of("Shop/Api"), Optional.empty(), Optional.empty())))
            .facts();

    assertThat(facts.diagnostics()).isNotEmpty();
    assertThat(facts.nodes()).extracting(node -> node.kind()).doesNotContain(NodeKind.REPOSITORY);
  }
}
