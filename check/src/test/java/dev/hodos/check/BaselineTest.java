package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.finding.FrozenFinding;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BaselineTest {

  private final Baseline baseline =
      new Baseline(List.of(new FrozenFinding("links", "README.md", "link `a.md` reaches no file")));

  @Test
  void frozenFindingThreeLinesLowerIsLeftOut() {
    assertThat(
            baseline.judge(
                List.of(new Finding("links", "README.md", 10, "link `a.md` reaches no file")),
                Set.of("links")))
        .isEmpty();
  }

  @Test
  void findingTheBaselineLacksIsTheOnlyOneReported() {
    Finding fresh = new Finding("links", "README.md", 12, "link `b.md` reaches no file");

    assertThat(
            baseline.judge(
                List.of(new Finding("links", "README.md", 7, "link `a.md` reaches no file"), fresh),
                Set.of("links")))
        .containsExactly(fresh);
  }

  @Test
  void secondFindingEqualToOneFrozenIsReported() {
    Finding second = new Finding("links", "README.md", 9, "link `a.md` reaches no file");

    assertThat(
            baseline.judge(
                List.of(
                    new Finding("links", "README.md", 7, "link `a.md` reaches no file"), second),
                Set.of("links")))
        .containsExactly(second);
  }

  @Test
  void fixedStoredFindingGivesOneStaleBaselineNamingItsEntry() {
    assertThat(baseline.judge(List.of(), Set.of("links")))
        .containsExactly(
            new Finding(
                "baseline",
                "README.md",
                1,
                "entry of gate `links` matches no finding: link `a.md` reaches no file"));
  }

  @Test
  void entryOfGateNotRunIsNeitherStaleNorUsed() {
    assertThat(baseline.judge(List.of(), Set.of("size"))).isEmpty();
  }
}
