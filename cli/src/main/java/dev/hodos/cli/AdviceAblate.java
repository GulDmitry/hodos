package dev.hodos.cli;

import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.cli.compose.GateRun;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Threshold;
import dev.hodos.nav.Corpus;
import dev.hodos.nav.ablate.Injection;
import dev.hodos.nav.ablate.RankedAblation;
import dev.hodos.nav.ablate.RecommendationAblation;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import picocli.CommandLine.Model.CommandSpec;

/** One advice kind's report: its recommendation applied in memory, the ranking before and after. */
final class AdviceAblate {

  private final CommandSpec spec;
  private final List<Path> roots;
  private List<List<Recommendation>> found = List.of();

  AdviceAblate(CommandSpec spec, List<Path> roots) {
    this.spec = spec;
    this.roots = roots;
  }

  String report(String kind, Threshold threshold, List<Arm> ranking, boolean tsv, Ground ground) {
    try {
      if (!RecommendationAblation.applies(kind)) {
        return RankedAblation.notMeasured(threshold, RecommendationAblation.refusal(kind), tsv);
      }
      List<Corpus> applied = applied(kind, ground);
      return new RankedAblation(threshold, ranking)
          .report(tsv, ground.cases(), ground.clean(), applied);
    } catch (CaseException e) {
      return RankedAblation.notMeasured(threshold, String.valueOf(e.getMessage()), tsv);
    }
  }

  private List<Corpus> applied(String kind, Ground ground) {
    if (found.isEmpty()) {
      found =
          roots.stream()
              .map(root ->
                  GateRun.of(
                          spec,
                          HodosCommand.root(spec).hosting(),
                          root,
                          Set.of(),
                          CacheAssembly.off())
                      .advice())
              .toList();
    }
    List<Corpus> clean = ground.clean();
    List<Optional<Recommendation>> first =
        IntStream.range(0, clean.size())
            .mapToObj(
                at -> found.get(at).stream().filter(each -> each.kind().equals(kind)).findFirst())
            .toList();
    if (first.stream().noneMatch(Optional::isPresent)) {
      throw new CaseException("the tree gives no `" + kind + "` recommendation to apply");
    }
    return IntStream.range(0, clean.size())
        .mapToObj(at ->
            first
                .get(at)
                .map(each ->
                    Injection.of(
                        clean.get(at),
                        ground.trees().get(at).summaries(),
                        RecommendationAblation.apply(
                            clean.get(at).tree(), each, new ConfigurationAssembly().mutator())))
                .orElse(clean.get(at)))
        .toList();
  }

  record Ground(List<Case> cases, List<Corpus> clean, List<Indexing.Indexed> trees) {}
}
