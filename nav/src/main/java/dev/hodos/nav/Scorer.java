package dev.hodos.nav;

import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.Effort;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Score;
import dev.hodos.core.nav.Step;
import dev.hodos.core.nav.Transcript;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

public final class Scorer {

  public Score score(Case asked, Transcript run) {
    Set<String> gold = Set.copyOf(asked.gold());
    List<String> named = run.outcome().named().stream().distinct().toList();
    double found = named.stream().filter(gold::contains).count();
    double recall = gold.isEmpty() ? 0 : found / gold.size();
    double precision = named.isEmpty() ? 0 : found / named.size();
    Set<String> opened = new LinkedHashSet<>();
    run.steps().forEach(step -> opened.addAll(step.opened()));
    return new Score(
        asked.id(),
        asked.caseClass() == CaseClass.CONTROL,
        run.outcome().ending(),
        new Accuracy(
            recall,
            precision,
            found == 0 ? 0 : 2 * recall * precision / (recall + precision),
            named.isEmpty() && run.outcome().ending() == Ending.ANSWERED),
        new Effort(
            run.contextTokens() + run.steps().stream().mapToInt(Step::tokens).sum(),
            firstGold(run, gold),
            run.hops(),
            opened.isEmpty()
                ? 0
                : (double) opened.stream().filter(gold::contains).count() / opened.size(),
            (int) run.steps().stream().filter(Step::wrongTool).count(),
            run.arm() != Arm.OWN
                && run.steps().stream()
                    .anyMatch(step -> VerbTools.named(step.call().tool()).isPresent())));
  }

  public double billed(Transcript run, Spending spending) {
    return spending.billed(
        run.usage().inputTokens(), run.usage().cacheWritten(), run.usage().cacheRead());
  }

  private static OptionalInt firstGold(Transcript run, Set<String> gold) {
    int read = run.contextTokens();
    for (Step step : run.steps()) {
      read += step.tokens();
      if (step.opened().stream().anyMatch(gold::contains)) {
        return OptionalInt.of(read);
      }
    }
    return OptionalInt.empty();
  }
}
