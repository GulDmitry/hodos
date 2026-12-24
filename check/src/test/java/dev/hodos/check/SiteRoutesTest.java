package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jspecify.annotations.Nullable;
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

    assertThat(new SiteRoutes(Optional.empty(), List.of()).target(link)).isEmpty();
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

    assertThat(new SiteRoutes(Optional.of(root), List.of()).target(link))
        .contains(new CanonicalId(target));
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

    assertThat(new SiteRoutes(Optional.of("site"), List.of()).target(link))
        .contains(new CanonicalId("docs/rules/style.md"));
  }

  @ParameterizedTest
  @CsvSource({
    "/commands/sql, commands/sql, docs/docs/commands/sql.md",
    "/formats/, formats/, docs/docs/formats/index.md",
    "/guide#usage, guide#usage, site/guide/README.md",
    "/notes, notes, "
  })
  void siteRouteWithNoSiteRootReachesTheOneDocumentWhosePathEndsWithIt(
      String route, String to, @Nullable String document) {
    Edge link =
        new Edge(
            new CanonicalId("AGENTS.md"),
            EdgeKind.LINKS,
            new CanonicalId(to),
            new Span("AGENTS.md", 3, 3),
            route,
            "usage");

    assertThat(
            new SiteRoutes(Optional.empty(), List.of())
                .reached(
                    link,
                    Set.of(
                        "docs/docs/commands/sql.md",
                        "docs/docs/formats/index.md",
                        "site/guide/README.md",
                        "docs/notes.md",
                        "blog/notes.md")))
        .isEqualTo(Optional.ofNullable(document).map(CanonicalId::new));
  }
}
