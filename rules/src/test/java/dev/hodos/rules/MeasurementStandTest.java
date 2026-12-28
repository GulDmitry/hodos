package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MeasurementStandTest {

  private final MeasurementPages pages = new MeasurementPages();

  @Test
  void aSectionThatRunsNavBenchLinksAnExistingStandFolder() {
    assertThat(pages.navSections()).as("sections that run nav bench").isNotEmpty();
    assertThat(pages.navSectionsLinkingNoStandFolder())
        .as("nav bench sections with no existing stand folder")
        .isEmpty();
  }

  @Test
  void aSectionNamingAPublicCorpusNamesItsCommit() {
    assertThat(pages.sectionsNamingAPublicCorpusWithoutItsCommit())
        .as("sections naming a public corpus without its commit")
        .isEmpty();
  }

  @Test
  void everyTopicHeadingIsOneDateAndOneTitle() {
    assertThat(pages.headingsNotDatedWithTitle())
        .as("headings that are not `## YYYY-MM-DD title`")
        .isEmpty();
  }

  @Test
  void aTopicPageListsItsSectionsNewestFirstAndTheIndexHasOneRowForEach() {
    assertThat(pages.sectionsDatedAfterTheOneAboveThem())
        .as("sections dated after the one above them")
        .isEmpty();
    assertThat(pages.sectionsWithNoRowInTheIndex())
        .as("sections with no row in the index")
        .isEmpty();
  }

  @Test
  void theIndexListsItsRowsNewestFirst() {
    assertThat(pages.indexRowsDatedAfterTheOneAboveThem())
        .as("index rows dated after the row above them")
        .isEmpty();
  }
}
