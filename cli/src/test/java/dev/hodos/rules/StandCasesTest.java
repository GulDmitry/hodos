package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.CaseClass;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class StandCasesTest {

  private final StandFiles stand = new StandFiles();

  @Test
  void everyGoldIdResolvesInItsCorpusAtItsCommit() {
    Map<String, Optional<String>> commits = stand.commits();
    Map<String, Set<String>> ids =
        commits.keySet().stream().collect(Collectors.toMap(Function.identity(), stand::ids));

    assertThat(stand.read())
        .isNotEmpty()
        .allSatisfy(each -> {
          String corpus = each.origin().corpus().orElse("");
          assertThat(commits).as(each.id()).containsEntry(corpus, each.origin().commit());
          assertThat(ids.get(corpus)).as(each.id()).containsAll(each.gold());
        });
  }

  @Test
  void noTaskHoldsTheTitleOrIdOfItsGold() {
    assertThat(stand.read())
        .allSatisfy(each ->
            assertThat(each.gold())
                .as(each.id())
                .noneSatisfy(gold ->
                    assertThat(StandFiles.words(each.task()))
                        .contains(StandFiles.words(gold.substring(gold.indexOf(':') + 1)))));
  }

  @Test
  void everyReadFirstRowHasExactlyOneCase() {
    assertThat(stand.caseRows()).containsExactlyInAnyOrderElementsOf(stand.readFirstRows());
  }

  @Test
  void everyCorpusHasControls() {
    assertThat(
            stand.read().stream()
                .filter(each -> each.caseClass() == CaseClass.CONTROL)
                .map(each -> each.origin().corpus().orElse(""))
                .collect(Collectors.toSet()))
        .containsExactlyInAnyOrderElementsOf(stand.commits().keySet());
  }

  @Test
  void everyCaseNamesTheRequirementOwingItOrItsGap() {
    Set<String> own = stand.ids(StandFiles.OWN);

    assertThat(stand.read())
        .allSatisfy(each ->
            assertThat(each.owes().map(own::contains).orElse(each.gap().isPresent()))
                .as(each.id())
                .isTrue());
  }

  @Test
  void twoCasesWithOneTaskClassAndOneGoldSetFailTheGate() {
    List<List<Object>> pinned =
        stand.read().stream()
            .filter(each -> each.caseClass() != CaseClass.CONTROL)
            .map(each -> List.<Object>of(each.caseClass(), Set.copyOf(each.gold())))
            .toList();

    assertThat(pinned).doesNotHaveDuplicates();
  }
}
