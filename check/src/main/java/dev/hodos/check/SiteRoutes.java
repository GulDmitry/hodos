package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.Prose;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

public final class SiteRoutes {

  private static final String ROUTE = "/";

  private final Optional<String> prefix;
  private final List<String> urls;

  public SiteRoutes(Optional<String> root, List<String> urls) {
    prefix =
        root.map(folder -> folder.replaceFirst("^\\.(?:/|$)", "").replaceFirst("/*$", ""))
            .map(folder -> folder.isEmpty() ? "" : folder + ROUTE);
    this.urls = urls.stream().map(url -> url.endsWith(ROUTE) ? url : url + ROUTE).toList();
  }

  Stream<String> owned(DocumentTree page) {
    return Prose.links(page)
        .map(Link::destination)
        .flatMap(destination ->
            urls.stream()
                .filter(destination::startsWith)
                .map(url -> destination.substring(url.length()).replaceFirst("[?#].*$", ""))
                .limit(1));
  }

  Optional<CanonicalId> target(Edge link) {
    if (!link.reference().startsWith(ROUTE)) {
      return Optional.of(link.to());
    }
    return prefix.map(folder -> new CanonicalId(folder + link.to().value()));
  }

  Optional<CanonicalId> reached(Edge link, Set<String> documents) {
    if (prefix.isPresent() || !link.reference().startsWith(ROUTE)) {
      return target(link);
    }
    String route = link.to().value().replaceFirst("#.*$", "").replaceFirst("/+$", "");
    List<String> ends =
        Stream.of(route + ".md", route + "/index.md", route + "/README.md", route)
            .map(end -> end.replaceFirst("^/", ""))
            .toList();
    List<String> found =
        documents.stream()
            .filter(document ->
                ends.stream().anyMatch(end -> document.equals(end) || document.endsWith("/" + end)))
            .toList();
    return found.size() == 1 ? Optional.of(new CanonicalId(found.getFirst())) : Optional.empty();
  }
}
