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
            "k 5: 1 of 1 cases found, recall 1.00", "k 2: 0 of 1 cases found, recall 0.00");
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

    assertThat(text).isEqualTo("k 1: 1 of 1 cases found, recall 1.00\n");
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
