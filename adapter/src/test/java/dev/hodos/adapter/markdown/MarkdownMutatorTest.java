package dev.hodos.adapter.markdown;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MarkdownMutatorTest {

  private final MarkdownMutator mutator = new MarkdownMutator();

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "See [the rule](specs/a.md#rule) here. | specs/a.md#rule | See [the rule](gone.md) here.",
        "- [**Sign** in](a.md) | a.md | - [**Sign** in](gone.md)",
        "[x](b.md \"The b\") and [y](a.md) | a.md | [x](b.md \"The b\") and [y](gone.md)",
        "'    [x](#purpose)' | #purpose | '    [x](gone.md)'"
      })
  void linkToTheReferenceIsRelinkedWhateverItsTextAnchorOrNeighbours(
      String line, String reference, String relinked) {
    assertThat(mutator.relink(line, reference, "gone.md")).contains(relinked);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "- [**Sign** in](a.md#top) | - [Terms](a.md#top)",
        "[`code` text](a.md#top). | [Terms](a.md#top)."
      })
  void linkWithMarkupInItsTextIsRetextedWhole(String line, String retexted) {
    assertThat(mutator.retext(line, "a.md#top", "Terms")).contains(retexted);
  }

  @Test
  void linkWithMarkupInItsTextIsUnlinkedKeepingItsMarkup() {
    assertThat(mutator.unlink("See [`code` **text**](a.md#top).", "a.md#top"))
        .contains("See `code` **text**.");
  }

  @Test
  void linkWithoutTextIsRelinkedRetextedAndUnlinkedAtItsOwnPlace() {
    assertThat(mutator.relink("see [](a.md) now", "a.md", "gone.md"))
        .contains("see [](gone.md) now");
    assertThat(mutator.retext("see [](a.md) now", "a.md", "Terms"))
        .contains("see [Terms](a.md) now");
    assertThat(mutator.unlink("see [](a.md) now", "a.md")).contains("see  now");
  }

  @Test
  void lineWithoutTheLinkIsNotChanged() {
    assertThat(mutator.relink("[x](a.md) and ![y](b.png)", "b.png", "gone.md")).isEmpty();
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "'### Requirement: Sign in' | Sign in | Sign out | '### Requirement: Sign out'",
        "'| ledger | book, ledger store | The ledger. |' | ledger | journal"
            + " | '| journal | book, ledger store | The ledger. |'",
        "'| `ledger` | | The book. |' | ledger | journal | '| `journal` | | The book. |'"
      })
  void titleInHeadingOrGlossaryRowIsRenamedThereAlone(
      String line, String title, String now, String renamed) {
    assertThat(mutator.retitle(line, title, now)).contains(renamed);
  }

  @Test
  void pageHoldsItsOneLinkOnItsLastLine() {
    assertThat(mutator.page("Terms", "glossary.md#token"))
        .isEqualTo("# Terms\n\n[Terms](glossary.md#token)\n");
  }

  @Test
  void documentOfRewrittenPageIsReadFromItsNewText() {
    assertThat(mutator.document("a.md", "# a\n\nText.\n")).isPresent();
  }
}
