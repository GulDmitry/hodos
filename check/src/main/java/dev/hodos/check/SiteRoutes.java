package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import java.util.Optional;

public final class SiteRoutes {

  private static final String ROUTE = "/";

  private final Optional<String> prefix;

  public SiteRoutes(Optional<String> root) {
    prefix =
        root.map(folder -> folder.replaceFirst("^\\.(?:/|$)", "").replaceFirst("/*$", ""))
            .map(folder -> folder.isEmpty() ? "" : folder + ROUTE);
  }

  Optional<CanonicalId> target(Edge link) {
    if (!link.reference().startsWith(ROUTE)) {
      return Optional.of(link.to());
    }
    return prefix.map(folder -> new CanonicalId(folder + link.to().value()));
  }
}
