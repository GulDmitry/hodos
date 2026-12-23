package dev.hodos.core.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DocumentTest {

  @Test
  void aDocumentKeepsItsLinksAndAnchorsWhenTheirSourceChanges() {
    Set<String> anchors = new HashSet<>(Set.of("purpose"));
    List<Link> links = new ArrayList<>(List.of(new Link("spec.md", 3)));
    Document document = new Document("README.md", anchors, links);

    anchors.add("later");
    links.clear();

    assertThat(document.anchors()).containsExactly("purpose");
    assertThat(document.links()).containsExactly(new Link("spec.md", 3));
  }
}
