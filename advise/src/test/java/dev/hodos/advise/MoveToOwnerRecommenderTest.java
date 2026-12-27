package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.finding.Finding;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class MoveToOwnerRecommenderTest {

  @Test
  void fiveIdsDeclaredOutsideTheirRangesFileGiveOneRecommendationNamingThemAndBothFiles() {
    List<Finding> findings =
        IntStream.rangeClosed(31, 35)
            .mapToObj(number ->
                new Finding(
                    "structure",
                    "specs/other.md",
                    number,
                    "id `R"
                        + number
                        + " is owned by specs/owner.md` is declared outside the file"
                        + " owning its range"))
            .toList();

    List<Recommendation> advised =
        new MoveToOwnerRecommender()
            .recommend(new FakeSpecTree(new TestGraphBuilder().build(), Map.of()), findings);

    assertThat(advised)
        .extracting(Recommendation::kind, Recommendation::targets, Recommendation::change)
        .containsExactly(
            tuple(
                "move-to-owner",
                List.of("specs/other.md", "specs/owner.md", "R31", "R32", "R33", "R34", "R35"),
                "move `R31`, `R32`, `R33`, `R34`, `R35` from `specs/other.md` to"
                    + " `specs/owner.md`, the file owning their range"));
    assertThat(advised).flatExtracting(Recommendation::clears).hasSize(5);
  }

  @Test
  void idOutsideItsRangesFileReportedByAnotherGateGivesNoRecommendation() {
    List<Finding> findings =
        List.of(
            new Finding(
                "links",
                "specs/other.md",
                31,
                "id `R31 is owned by specs/owner.md` is declared outside the file owning its"
                    + " range"));

    assertThat(
            new MoveToOwnerRecommender()
                .recommend(new FakeSpecTree(new TestGraphBuilder().build(), Map.of()), findings))
        .isEmpty();
  }
}
