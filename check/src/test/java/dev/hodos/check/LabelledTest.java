package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LabelledTest {

  @Test
  void whenThreeFindingsHoldLabelsRightRightWrongAndOneHoldsNoneThenTwoOfThreeAndOneUnlabelled() {
    List<Finding> findings =
        List.of(
            new Finding("hidden", "a.md", 3, "m"),
            new Finding("hidden", "a.md", 5, "m"),
            new Finding("hidden", "b.md", 3, "m"),
            new Finding("hidden", "b.md", 9, "m"));
    Map<String, Boolean> labels = Map.of("a.md:3", true, "a.md:5", true, "b.md:3", false);

    Labelled labelled = Labelled.of(findings, labels);

    assertThat(labelled).isEqualTo(new Labelled(2, 3, 1));
    assertThat(labelled.printed()).isEqualTo("precision: 2 of 3, 1 unlabelled");
  }

  @Test
  void whenNoFindingHoldsLabelThenNoneIsRightAndAllAreUnlabelled() {
    assertThat(Labelled.of(List.of(new Finding("hidden", "a.md", 3, "m")), Map.of()).printed())
        .isEqualTo("precision: 0 of 0, 1 unlabelled");
  }
}
