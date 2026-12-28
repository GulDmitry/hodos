package dev.hodos.adapter.structurizr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.Node;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DslWorkspaceTest {

  @TempDir private Path root;

  @Test
  void dslWithAnIncludeGivesTheSameNodesAsItsExport() throws IOException {
    Files.writeString(
        root.resolve("workspace.dsl"),
        """
        workspace {
          model {
            !include shop.dsl
          }
        }
        """);
    Files.writeString(
        root.resolve("shop.dsl"),
        """
        shop = softwareSystem "Shop" {
          web = container "Web" "" "Angular"
          api = container "Api" "" "Spring Boot"
          web -> api "reads orders" "HTTPS/JSON"
        }
        """);
    String export =
        """
        {"model": {"softwareSystems": [{"id": "1", "name": "Shop", "containers": [
          {"id": "2", "name": "Web", "technology": "Angular"},
          {"id": "3", "name": "Api", "technology": "Spring Boot"}
        ]}]}}
        """;

    var fromDsl =
        new WorkspaceLayer(
                new TreeMap<>(
                    Map.of(
                        "workspace.dsl", new DslWorkspace(root.resolve("workspace.dsl")).json())))
            .facts();
    var fromExport = new WorkspaceLayer(new TreeMap<>(Map.of("workspace.json", export))).facts();

    assertThat(fromDsl.nodes())
        .extracting(Node::id)
        .isEqualTo(fromExport.nodes().stream().map(Node::id).toList());
    assertThat(fromDsl.nodes())
        .extracting(node -> node.fields().get("technology"))
        .isEqualTo(
            fromExport.nodes().stream().map(node -> node.fields().get("technology")).toList());
    assertThat(fromDsl.edges()).hasSize(3);
    assertThat(fromDsl.diagnostics()).isEmpty();
  }

  @Test
  void dslNamingUrlIncludeIsRefusedAndNothingIsFetched() throws IOException {
    Path file =
        Files.writeString(
            root.resolve("workspace.dsl"),
            """
            workspace {
              model {
                !include https://example.invalid/shop.dsl
              }
            }
            """);

    assertThatThrownBy(() -> new DslWorkspace(file).json())
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(
            file
                + ": the DSL includes the URL `https://example.invalid/shop.dsl`; hodos fetches nothing");
  }

  @Test
  void dslRunningOneScriptIsRefusedAndNoScriptRuns() throws IOException {
    Path file =
        Files.writeString(
            root.resolve("workspace.dsl"),
            """
            workspace {
              model {
                !script groovy {
                  new java.io.File("ran.txt").text = "x"
                }
              }
            }
            """);

    assertThatThrownBy(() -> new DslWorkspace(file).json())
        .hasMessageContaining("!script is not permitted");
    assertThat(Path.of("ran.txt")).doesNotExist();
  }
}
