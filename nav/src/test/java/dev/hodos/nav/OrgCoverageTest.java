package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.OrgRow;
import dev.hodos.core.nav.RowClass;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OrgCoverageTest {

  @Test
  void rowOfTheAsIsStateWhoseFactsAreAllGeneratedIsCovered() {
    OrgCoverage coverage =
        new OrgCoverage(
            List.of(
                new OrgRow("s1#r1", RowClass.AS_IS, Set.of("a#route:x", "a#route:y")),
                new OrgRow("s2#r2", RowClass.AS_IS, Set.of("a#route:x", "a#route:gone"))),
            Set.of("a#route:x", "a#route:y", "a#route:extra"));

    assertThat(coverage.text())
        .isEqualTo(
            """
            sections: 1 of 2 covered
            as-is: 1 of 2 rows covered
            to-be: 0 rows, counted apart, 0 with every fact generated
            intent: 0 rows, outside the denominator
            generated facts no written row names: 1 of 3
            missed: s2#r2
            """);
  }

  @Test
  void intentRowLeavesTheDenominator() {
    OrgCoverage coverage =
        new OrgCoverage(
            List.of(
                new OrgRow("s1#r1", RowClass.AS_IS, Set.of("a#route:x")),
                new OrgRow("s2#r2", RowClass.INTENT, Set.of())),
            Set.of("a#route:x"));

    assertThat(coverage.totals())
        .contains("sections: 1 of 1 covered")
        .contains("as-is: 1 of 1 rows covered")
        .contains("intent: 1 rows, outside the denominator");
  }

  @Test
  void rowOfTheToBeStateIsCountedApartFromOneMiss() {
    OrgCoverage coverage =
        new OrgCoverage(
            List.of(new OrgRow("s1#r1", RowClass.TO_BE, Set.of("a#route:later"))), Set.of());

    assertThat(coverage.text())
        .contains("as-is: 0 of 0 rows covered")
        .contains("to-be: 1 rows, counted apart, 0 with every fact generated")
        .doesNotContain("missed");
  }

  @Test
  void privateCoveragePrintsNoRowId() {
    OrgCoverage coverage =
        new OrgCoverage(
            List.of(new OrgRow("secret-section#r1", RowClass.AS_IS, Set.of("a#route:gone"))),
            Set.of());

    assertThat(coverage.totals()).doesNotContain("secret-section").doesNotContain("missed");
  }
}
