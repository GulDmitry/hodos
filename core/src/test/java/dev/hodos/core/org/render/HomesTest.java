package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class HomesTest {

  private final Span model = new Span("model/workspace.json", 1, 1);
  private final Node api =
      new Node(new CanonicalId("#container:shop/api"), NodeKind.CONTAINER, "architecture", model);
  private final Node web =
      new Node(new CanonicalId("#container:shop/web"), NodeKind.CONTAINER, "architecture", model);
  private final Node mono =
      new Node(
          new CanonicalId("#repository:mono"),
          NodeKind.REPOSITORY,
          "architecture",
          new Span("mono", 1, 1));
  private final Edge ownsApi = new Edge(mono.id(), EdgeKind.OWNS, api.id(), model, "", "");
  private final Edge ownsWeb = new Edge(mono.id(), EdgeKind.OWNS, web.id(), model, "", "");

  private Node fact(String file, Map<String, String> fields) {
    return new Node(
        new CanonicalId("#entity:Order"),
        NodeKind.ENTITY,
        "code",
        new Span(file, 1, 1),
        new TreeMap<>(fields));
  }

  @Test
  void factNamingOneContainerInItsFieldIsHomedThere() {
    Homes homes = new Homes(new Graph(List.of(api, web), List.of(), List.of()));

    assertThat(homes.container(fact("elsewhere/A.java", Map.of("container", "shop/web"))))
        .contains("#container:shop/web");
  }

  @Test
  void factNamingNoKnownContainerIsHomedByTheFolderOfItsFile() {
    Homes homes =
        new Homes(new Graph(List.of(api, web, mono), List.of(ownsApi, ownsWeb), List.of()));

    assertThat(homes.container(fact("mono/web/A.java", Map.of("container", "shop/gone"))))
        .contains("#container:shop/web");
  }

  @Test
  void fileOutsideEveryContainerFolderIsHomedInTheFirstContainerOfItsRepository() {
    Homes homes =
        new Homes(new Graph(List.of(api, web, mono), List.of(ownsWeb, ownsApi), List.of()));

    assertThat(homes.container(fact("mono/src/A.java", Map.of()))).contains("#container:shop/api");
  }

  @Test
  void fileInTheFolderOfTheSecondContainerOfItsRepositoryIsNotHomedInTheFirst() {
    Homes homes =
        new Homes(new Graph(List.of(api, web, mono), List.of(ownsApi, ownsWeb), List.of()));

    assertThat(homes.container(fact("mono/web/A.java", Map.of()))).contains("#container:shop/web");
  }

  @Test
  void fileInOneNestedRepositoryBelongsToTheNestedOne() {
    Node nested =
        new Node(
            new CanonicalId("#repository:web"),
            NodeKind.REPOSITORY,
            "architecture",
            new Span("mono/web", 1, 1));
    Node outer =
        new Node(
            new CanonicalId("#repository:aaa"),
            NodeKind.REPOSITORY,
            "architecture",
            new Span("mono", 1, 1));
    Homes homes = new Homes(new Graph(List.of(outer, nested), List.of(), List.of()));

    assertThat(homes.repositoryOf("mono/web/A.java")).isEqualTo(Optional.of("web"));
  }

  @Test
  void factNamedLikeOneFolderIsNoRepository() {
    Node docs =
        new Node(
            new CanonicalId("#entity:docs"), NodeKind.ENTITY, "code", new Span("x/A.java", 1, 1));
    Homes homes = new Homes(new Graph(List.of(docs), List.of(), List.of()));

    assertThat(homes.repositoryOf("docs/A.java")).isEmpty();
  }
}
