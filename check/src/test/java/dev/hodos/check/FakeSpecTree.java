package dev.hodos.check;

import dev.hodos.core.model.Document;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Set;

record FakeSpecTree(List<Document> documents, Set<String> otherFiles) implements SpecTree {

  @Override
  public boolean holds(String path) {
    return otherFiles.contains(path)
        || documents.stream().anyMatch(document -> document.path().equals(path));
  }
}
