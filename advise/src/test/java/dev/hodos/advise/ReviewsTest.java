package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.finding.Finding;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReviewsTest {

  @Test
  void findingOneRecommendationClearsIsPrintedWithItBesideAndTheOthersFollowTheFindings() {
    Finding size = new Finding("size", "a.md", 1, "page `a.md` holds 18 lines");
    Finding link = new Finding("links", "a.md", 3, "link `b.md` reaches no file");

    String text =
        Reviews.text(
            Reviews.of(
                List.of(size, link),
                List.of(
                    new Recommendation(
                        "split-node",
                        List.of("a.md"),
                        "divide `a.md`",
                        List.of("a.md:1: page `a.md` holds 18 lines"),
                        new Evidence(false, "the split-node ablation")),
                    new Recommendation(
                        "flatten-index",
                        List.of("index.md"),
                        "link every page",
                        List.of("depth 3"),
                        new Evidence(true, "docs/measurements.md#flatten-index")))));

    assertThat(text)
        .isEqualTo(
            """
            a.md:1: page `a.md` holds 18 lines [size]
              advice: split-node `a.md`: divide `a.md` [unmeasured]
            a.md:3: link `b.md` reaches no file [links]
            measured:
            - flatten-index: `index.md`
              change: link every page
              clears: depth 3
              evidence: docs/measurements.md#flatten-index
            """);
  }

  @Test
  void findingClearedByKindMeasuredHarmfulShowsItsAdviceMarkedHarmful() {
    Finding size = new Finding("size", "a.md", 1, "page `a.md` holds 18 lines");

    String text =
        Reviews.text(
            Reviews.of(
                List.of(size),
                List.of(
                    new Recommendation(
                        "split-node",
                        List.of("a.md"),
                        "divide `a.md`",
                        List.of("a.md:1: page `a.md` holds 18 lines"),
                        new Evidence(false, true, "the split-node ablation")))));

    assertThat(text)
        .isEqualTo(
            """
            a.md:1: page `a.md` holds 18 lines [size]
              advice: split-node `a.md`: divide `a.md` [harmful]
            """);
  }
}
