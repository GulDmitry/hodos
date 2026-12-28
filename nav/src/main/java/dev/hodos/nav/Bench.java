package dev.hodos.nav;

import dev.hodos.core.config.NavLimits;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Ran;
import dev.hodos.core.nav.Transcript;
import dev.hodos.core.port.Runs;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class Bench {

  private final Spend spend;
  private final NavLimits limits;
  private final InstantSource clock;

  public Bench(Spend spend, NavLimits limits, InstantSource clock) {
    this.spend = spend;
    this.limits = limits;
    this.clock = clock;
  }

  public static Case asRun(Case each, String corpus) {
    return each.origin().corpus().filter(named -> !named.equals(corpus)).isPresent()
        ? new Case(
            each.id(),
            each.task(),
            List.of(),
            CaseClass.CONTROL,
            each.owes(),
            each.gap(),
            each.origin())
        : each;
  }

  public BenchReport run(
      List<Benched> trees, List<Case> cases, int seeds, Runs runs, Consumer<Ran> each) {
    if (seeds < Navigation.SEEDS) {
      throw new CaseException(
          "a bench runs "
              + Navigation.SEEDS
              + " seeds or more, and the key `nav.seeds` names "
              + seeds);
    }
    List<String> names = trees.stream().map(Benched::corpus).toList();
    List<Case> asked = cases.stream().map(one -> asRun(one, home(one, names))).toList();
    List<List<Walker>> walkers =
        trees.stream()
            .map(tree -> {
              List<Case> own =
                  asked.stream().filter(one -> home(one, names).equals(tree.corpus())).toList();
              return tree.arms().stream().map(tools -> walker(tree.corpus(), tools, own)).toList();
            })
            .toList();
    List<Supplier<Optional<Ran>>> jobs =
        asked.stream()
            .flatMap(one ->
                walkers.get(names.indexOf(home(one, names))).stream()
                    .flatMap(walker -> seeded(walker, one, seeds)))
            .toList();
    List<Ran> done = new ArrayList<>();
    runs.all(
        jobs,
        ran ->
            ran.ifPresent(one -> {
              each.accept(one);
              done.add(one);
            }));
    spend
        .past()
        .ifPresent(ceiling -> {
          throw new SpendException(ceiling);
        });
    return new BenchReport(
        trees.isEmpty() ? List.of() : trees.getFirst().arms().stream().map(ArmTools::arm).toList(),
        done,
        spend.spending(),
        spend.calls());
  }

  private Walker walker(String corpus, ArmTools tools, List<Case> own) {
    NavRun run =
        new NavRun(tools.arm().arm() == Arm.ORACLE ? new Oracle(own) : spend, limits, clock);
    run.verify(tools, own);
    return new Walker(corpus, tools, run);
  }

  private Stream<Supplier<Optional<Ran>>> seeded(Walker walker, Case one, int seeds) {
    return IntStream.rangeClosed(1, seeds)
        .mapToObj(seed ->
            () ->
                spend.past().isPresent()
                    ? Optional.empty()
                    : Optional.of(walked(walker, seed, one)));
  }

  private Ran walked(Walker walker, int seed, Case asked) {
    Instant start = clock.instant();
    Transcript transcript = walker.run().run(walker.tools(), List.of(asked)).getFirst();
    return new Ran(
        walker.corpus(),
        seed,
        asked,
        transcript,
        new Scorer().score(asked, transcript),
        Duration.between(start, clock.instant()).toSeconds());
  }

  private static String home(Case each, List<String> names) {
    return each.origin().corpus().filter(names::contains).orElse(names.getFirst());
  }

  private record Walker(String corpus, ArmTools tools, NavRun run) {}
}
