package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.CaseClass;
import java.util.List;
import org.junit.jupiter.api.Test;

class CeilingTest {

  @Test
  void goldRankedThirdIsFoundAtFiveAndMissedAtTwo() {
    List<String> text =
        new Ceiling(_ -> List.of("check#a", "check#b", "check#links", "check#c", "check#d"))
            .text(
                List.of(new TestCaseBuilder().gold(CaseClass.SINGLE, "check#links").build()),
                List.of(5, 2))
            .lines()
            .toList();

    assertThat(text)
        .containsExactly(
            "k 5: 1 of 1 cases found, recall 1.00",
            "k 2: 0 of 1 cases found, recall 0.00",
            "mrr 0.33");
  }

  @Test
  void goldRankedThirdGivesRowOfMrrOneThirdFoundAtFiveMissedAtTwo() {
    String rows =
        new Ceiling(_ -> List.of("check#a", "check#b", "check#links", "check#c", "check#d"))
            .rows(
                "search",
                "tree",
                List.of(new TestCaseBuilder().gold(CaseClass.SINGLE, "check#links").build()),
                List.of(5, 2));

    assertThat(Ceiling.header(List.of(5, 2)) + rows)
        .isEqualTo("corpus\tarm\tcase\tmrr\tfound@5\tfound@2\ntree\tsearch\tabc-1\t0.33\t1\t0\n");
  }

  @Test
  void goldAbsentFromTheRankingGivesMrrZero() {
    String rows =
        new Ceiling(_ -> List.of("check#a"))
            .rows(
                "flat",
                "tree",
                List.of(new TestCaseBuilder().gold(CaseClass.SINGLE, "check#links").build()),
                List.of(1));

    assertThat(rows).isEqualTo("tree\tflat\tabc-1\t0.00\t0\n");
  }

  @Test
  void caseWithSeveralGoldTakesTheRankOfItsFirstGoldForMrr() {
    String rows =
        new Ceiling(_ -> List.of("check#a", "check#links", "check#b"))
            .rows(
                "flat",
                "tree",
                List.of(
                    new TestCaseBuilder()
                        .gold(CaseClass.SEVERAL, "check#b", "check#links")
                        .build()),
                List.of(2));

    assertThat(rows).isEqualTo("tree\tflat\tabc-1\t0.50\t0\n");
  }

  @Test
  void caseWithNoGoldIsLeftOut() {
    String text =
        new Ceiling(_ -> List.of("check#a", "check#b", "check#links", "check#c", "check#d"))
            .text(
                List.of(
                    new TestCaseBuilder().gold(CaseClass.CONTROL).build(),
                    new TestCaseBuilder().id("abc-2").gold(CaseClass.SINGLE, "check#a").build()),
                List.of(1));

    assertThat(text).isEqualTo("k 1: 1 of 1 cases found, recall 1.00\nmrr 1.00\n");
  }

  @Test
  void runTwiceGivesTheSameOutput() {
    Ceiling ceiling =
        new Ceiling(_ -> List.of("check#a", "check#b", "check#links", "check#c", "check#d"));
    List<dev.hodos.core.nav.Case> cases =
        List.of(new TestCaseBuilder().gold(CaseClass.SINGLE, "check#links").build());

    assertThat(ceiling.text(cases, List.of(5, 10))).isEqualTo(ceiling.text(cases, List.of(5, 10)));
  }
}
