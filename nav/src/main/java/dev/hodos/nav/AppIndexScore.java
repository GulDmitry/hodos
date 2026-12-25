package dev.hodos.nav;

import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.TaskRun;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

public record AppIndexScore(List<TaskRun> runs, int ceiling) {

  public static final int SEEDS = 3;

  public AppIndexScore {
    runs = List.copyOf(runs);
    if (runs.stream()
            .map(run -> run.arm() + "\n" + run.task() + "\n" + run.seed())
            .distinct()
            .count()
        < runs.size()) {
      throw new CaseException("the results hold one task, arm and seed twice");
    }
    int fewest =
        runs.stream()
            .collect(
                Collectors.groupingBy(
                    run -> run.arm() + "\n" + run.task(),
                    Collectors.mapping(TaskRun::seed, Collectors.toSet())))
            .values()
            .stream()
            .mapToInt(Set::size)
            .min()
            .orElse(0);
    if (fewest < SEEDS) {
      throw new CaseException(
          "a score needs at least "
              + SEEDS
              + " seeds of every task in every arm; the fewest the results hold is "
              + fewest);
    }
  }

  public String totals() {
    Map<String, List<TaskRun>> byArm = byArm();
    StringBuilder text = new StringBuilder();
    byArm.forEach((arm, ran) ->
        text.append(
            String.format(
                Locale.ROOT,
                "%s: passed %.2f of %d runs, %d past the ceiling of %d tokens; %.1f tokens and"
                    + " %.1f steps a run\n",
                arm,
                ran.stream().mapToInt(this::passed).average().orElse(0),
                ran.size(),
                ran.stream().filter(run -> run.tokens() > ceiling).count(),
                ceiling,
                ran.stream().mapToInt(TaskRun::tokens).average().orElse(0),
                ran.stream().mapToInt(TaskRun::steps).average().orElse(0))));
    String first = byArm.keySet().iterator().next();
    byArm.keySet().stream().skip(1).forEach(arm -> text.append(difference(first, arm)));
    return text.toString();
  }

  public String text() {
    StringBuilder text = new StringBuilder(totals());
    Map<String, Map<String, List<TaskRun>>> byTask =
        runs.stream()
            .collect(
                Collectors.groupingBy(
                    TaskRun::task,
                    TreeMap::new,
                    Collectors.groupingBy(TaskRun::arm, LinkedHashMap::new, Collectors.toList())));
    byTask.forEach((task, arms) ->
        text.append(task)
            .append(": ")
            .append(
                arms.entrySet().stream()
                    .map(arm ->
                        arm.getKey()
                            + " "
                            + arm.getValue().stream().mapToInt(this::passed).sum()
                            + "/"
                            + arm.getValue().size())
                    .collect(Collectors.joining(", ")))
            .append('\n'));
    return text.toString();
  }

  private String difference(String first, String arm) {
    Map<String, Integer> baseline = outcomes(first);
    ClusteredError error =
        ClusteredError.of(
            outcomes(arm).entrySet().stream()
                .filter(outcome -> baseline.containsKey(outcome.getKey()))
                .map(outcome ->
                    new Paired(
                        outcome.getKey().substring(0, outcome.getKey().indexOf('\n')),
                        outcome.getValue() - baseline.getOrDefault(outcome.getKey(), 0)))
                .toList());
    return String.format(
        Locale.ROOT, "%s - %s: passed %.2f, %s\n", arm, first, error.mean(), error.text());
  }

  private Map<String, Integer> outcomes(String arm) {
    return runs.stream()
        .filter(run -> run.arm().equals(arm))
        .collect(
            Collectors.toMap(
                run -> run.task() + "\n" + run.seed(), this::passed, Integer::sum, TreeMap::new));
  }

  private Map<String, List<TaskRun>> byArm() {
    return runs.stream()
        .collect(Collectors.groupingBy(TaskRun::arm, LinkedHashMap::new, Collectors.toList()));
  }

  private int passed(TaskRun run) {
    return run.passed() && run.tokens() <= ceiling ? 1 : 0;
  }
}
