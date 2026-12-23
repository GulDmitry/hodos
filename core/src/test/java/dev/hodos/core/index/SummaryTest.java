package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Size;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SummaryTest {

  @Test
  void firstShallSentenceIsTheSummaryPrefixedByItsCapability() {
    String summary =
        new Summary(200)
            .of(
                "check",
                "A gate reads its tree",
                Prose.of(
                    "Gates are pure. A gate SHALL read only the tree it is given. It MUST stop."));

    assertThat(summary).isEqualTo("check: A gate SHALL read only the tree it is given.");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "20 | A gate SHALL read only the tree it is given. | check: A gate SHALL read",
        "44 | A gate SHALL read only the tree it is given. | check: A gate SHALL read only the tree"
            + " it is given.",
        "5 | Supercalifragilistic SHALL stop. | check: A gate reads its tree"
      })
  void sentencePastTheCapEndsOnWordBorderAtOrUnderTheCap(int cap, String sentence, String cut) {
    String summary = new Summary(cap).of("check", "A gate reads its tree", Prose.of(sentence));

    assertThat(summary).isEqualTo(cut);
  }

  @Property
  boolean cutSentenceIsPrefixEndingOnWordBorderAtOrUnderTheCap(
      @ForAll @Size(min = 1, max = 30)
          List<@AlphaChars @StringLength(min = 1, max = 9) String> words,
      @ForAll @IntRange(min = 10, max = 80) int cap) {
    String sentence = "It SHALL " + String.join(" ", words) + ".";

    String cut = new Summary(cap).of("c", "title", Prose.of(sentence)).substring("c: ".length());

    return cut.length() <= cap
        && sentence.startsWith(cut)
        && (cut.length() == sentence.length() || sentence.charAt(cut.length()) == ' ');
  }

  @Test
  void requirementWithoutNormativeSentenceIsSummarisedByItsTitle() {
    String summary =
        new Summary(200)
            .of("check", "A gate reads its tree", Prose.of("Gates are pure. They shall stop."));

    assertThat(summary).isEqualTo("check: A gate reads its tree");
  }

  @Test
  void fullStopInsideCodeSpanDoesNotEndTheSentence() {
    String summary =
        new Summary(200)
            .of("index", "Built", Prose.of("`hodos index` SHALL write `.hodos/index. json` once."));

    assertThat(summary).isEqualTo("index: `hodos index` SHALL write `.hodos/index. json` once.");
  }

  @Test
  void cutSummaryEndsBeforeTheCodeSpanItWouldSplit() {
    String summary =
        new Summary(24)
            .of("check", "Gates", Prose.of("A gate SHALL read `only the tree` it is given."));

    assertThat(summary).isEqualTo("check: A gate SHALL read");
  }
}
