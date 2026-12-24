package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Span;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SiteRoutesTest {

  @Test
  void siteRouteWithNoSiteRootHasNoTarget() {
    Edge link =
        new Edge(
            new CanonicalId("docs/usage.md"),
            EdgeKind.LINKS,
            new CanonicalId("getting-started/usage"),
            new Span("docs/usage.md", 3, 3),
            "/getting-started/usage",
            "usage");

    assertThat(new SiteRoutes(Optional.empty()).target(link)).isEmpty();
  }

  @ParameterizedTest
  @CsvSource({
    ".,       specs/README.md#purpose",
    "./,      specs/README.md#purpose",
    "site,    site/specs/README.md#purpose",
    "./site/, site/specs/README.md#purpose",
    ".site,   .site/specs/README.md#purpose",
    "./.site, .site/specs/README.md#purpose"
  })
  void siteRouteIsResolvedFromTheSiteRoot(String root, String target) {
    Edge link =
        new Edge(
            new CanonicalId("docs/usage.md"),
            EdgeKind.LINKS,
            new CanonicalId("specs/README.md#purpose"),
            new Span("docs/usage.md", 3, 3),
            "/specs/README.md#purpose",
            "the index");

    assertThat(new SiteRoutes(Optional.of(root)).target(link)).contains(new CanonicalId(target));
  }

  @Test
  void relativeLinkKeepsItsTargetWhateverTheSiteRoot() {
    Edge link =
        new Edge(
            new CanonicalId("docs/usage.md"),
            EdgeKind.LINKS,
            new CanonicalId("docs/rules/style.md"),
            new Span("docs/usage.md", 3, 3),
            "rules/style.md",
            "style");

    assertThat(new SiteRoutes(Optional.of("site")).target(link))
        .contains(new CanonicalId("docs/rules/style.md"));
  }
}
