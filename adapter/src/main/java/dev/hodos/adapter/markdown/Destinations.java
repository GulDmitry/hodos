package dev.hodos.adapter.markdown;

import dev.hodos.core.graph.CanonicalId;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

final class Destinations {

  private final String document;

  Destinations(String document) {
    this.document = document;
  }

  Optional<URI> resolve(String destination) {
    try {
      return Optional.of(new URI(null, null, document, null).resolve(new URI(destination)));
    } catch (URISyntaxException _) {
      return Optional.empty();
    }
  }

  static boolean isOutside(URI target) {
    return target.isAbsolute() || target.getRawAuthority() != null;
  }

  static CanonicalId id(URI target) {
    String path = target.getPath().replaceFirst("^/", "");
    String anchor = target.getFragment();
    return anchor == null || anchor.isEmpty()
        ? new CanonicalId(path)
        : CanonicalId.declared(path, anchor);
  }
}
