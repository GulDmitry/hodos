package dev.hodos.adapter.markdown;

import dev.hodos.core.graph.CanonicalId;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.regex.Pattern;

final class Destinations {

  private static final Pattern SCHEME_OR_HOST = Pattern.compile("^(?:[A-Za-z][A-Za-z0-9+.-]*:|//)");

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

  // Read from the text: a URL template holding a placeholder has a scheme yet is no URI.
  static boolean isOutside(String destination) {
    return SCHEME_OR_HOST.matcher(destination).find();
  }

  static CanonicalId id(URI target) {
    String path = target.getPath().replaceFirst("^/", "");
    String anchor = target.getFragment();
    return anchor == null || anchor.isEmpty()
        ? new CanonicalId(path)
        : CanonicalId.declared(path, anchor);
  }
}
