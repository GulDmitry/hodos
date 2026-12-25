package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SiteTest {

  private final SitePage page = new SitePage();

  @Test
  void siteHoldsItsPageItsStyleAndItsIcon() {
    assertThat(page.holds("index.html")).isTrue();
    assertThat(page.holds("style.css")).isTrue();
    assertThat(page.holds("favicon.svg")).isTrue();
  }

  @Test
  void everyLocalLinkOfTheSitePageResolvesToFileInSite() {
    assertThat(page.localLinks())
        .isNotEmpty()
        .allSatisfy(link -> assertThat(page.holds(link)).as(link).isTrue());
  }

  @Test
  void everyRepositoryLinkOfTheSitePageNamesTrackedFileOnMain() {
    assertThat(page.repositoryLinks())
        .isNotEmpty()
        .allSatisfy(link -> assertThat(page.treeHolds(link)).as(link).isTrue());
  }

  @Test
  void sitePageLoadsNothingFromAnotherHost() {
    assertThat(page.loadedFromAnotherHost()).isEmpty();
  }
}
