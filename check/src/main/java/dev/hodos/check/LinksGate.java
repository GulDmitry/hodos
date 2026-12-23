package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.model.Document;
import dev.hodos.core.model.Finding;
import dev.hodos.core.model.Link;
import dev.hodos.core.port.SpecTree;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class LinksGate implements Gate {

  private static final String ID = "links";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public List<Finding> findings(SpecTree tree) {
    List<Document> documents = tree.documents();
    Map<String, Document> byPath =
        documents.stream().collect(Collectors.toMap(Document::path, Function.identity()));
    return documents.stream()
        .flatMap(document ->
            document.links().stream()
                .flatMap(link -> broken(tree, byPath, document, link).stream()))
        .toList();
  }

  private Optional<Finding> broken(
      SpecTree tree, Map<String, Document> byPath, Document document, Link link) {
    return target(document, link)
        .map(target -> unreached(tree, byPath, target))
        .orElseGet(() -> Optional.of("is not a link a reader can follow"))
        .map(problem ->
            new Finding(
                ID, document.path(), link.line(), "link `" + link.destination() + "` " + problem));
  }

  private Optional<URI> target(Document document, Link link) {
    try {
      return Optional.of(
          new URI(null, null, document.path(), null).resolve(new URI(link.destination())));
    } catch (URISyntaxException _) {
      return Optional.empty();
    }
  }

  private Optional<String> unreached(SpecTree tree, Map<String, Document> byPath, URI target) {
    if (target.isAbsolute() || target.getRawAuthority() != null) {
      return Optional.empty();
    }
    String path = target.getPath().replaceFirst("^/", "");
    if (!tree.holds(path)) {
      return Optional.of("reaches no file");
    }
    String anchor = target.getFragment();
    Document document = byPath.get(path);
    if (anchor == null || anchor.isEmpty() || document == null) {
      return Optional.empty();
    }
    return document.anchors().contains(anchor)
        ? Optional.empty()
        : Optional.of("reaches no heading `" + anchor + "` in " + path);
  }
}
