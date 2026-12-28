package dev.hodos.cli;

import dev.hodos.adapter.nav.CaseReader;
import dev.hodos.adapter.nav.ThresholdFile;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Threshold;
import dev.hodos.nav.Corpus;
import dev.hodos.nav.Rankings;
import dev.hodos.nav.ablate.RankedAblation;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

final class RankedAblate {

  private final CommandSpec spec;
  private final Options options;

  RankedAblate(CommandSpec spec, Options options) {
    this.spec = spec;
    this.options = options;
  }

  int run(ThresholdFile files) {
    boolean tsv = tsv();
    try {
      List<String> defects =
          options.defect().isEmpty() ? files.defects() : List.of(options.defect());
      List<Arm> ranking =
          new RankedArms(spec)
              .of(
                  options.arms().isEmpty()
                      ? Rankings.arms().stream().map(Arm::label).toList()
                      : options.arms());
      List<Indexing.Indexed> trees =
          options.roots().stream().map(root -> new Indexing(spec).index(root, false)).toList();
      Navigation nav = trees.getFirst().configuration().nav();
      List<String> names = BenchCorpora.names(options.roots());
      List<Corpus> clean =
          IntStream.range(0, trees.size())
              .mapToObj(at ->
                  BenchCorpora.corpus(
                      names.get(at), options.roots().get(at), trees.get(at), nav, false))
              .toList();
      List<Case> cases = new CaseReader().read(options.directory());
      if (tsv) {
        spec.commandLine().getOut().print(RankedAblation.header());
      }
      AdviceAblate.Ground ground = new AdviceAblate.Ground(cases, clean, trees);
      for (String each : defects) {
        measure(each, files.read(each), ranking, tsv, ground);
      }
      if (options.defect().isEmpty()) {
        AdviceAblate advice = new AdviceAblate(spec, options.roots());
        for (String kind : files.advice()) {
          spec.commandLine()
              .getOut()
              .print(advice.report(kind, files.readAdvice(kind), ranking, tsv, ground));
        }
      }
      spec.commandLine().getOut().flush();
    } catch (CaseException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
    return 0;
  }

  private boolean tsv() {
    boolean tsv = "tsv".equals(options.format());
    if (!tsv && !"text".equals(options.format())) {
      throw new ParameterException(spec.commandLine(), "Unknown format: " + options.format());
    }
    return tsv;
  }

  private void measure(
      String each,
      Threshold threshold,
      List<Arm> ranking,
      boolean tsv,
      AdviceAblate.Ground ground) {
    try {
      RankedAblation ablation = new RankedAblation(threshold, ranking);
      List<Corpus> injected =
          new InjectedCorpora(each, options.seed()).into(ground.clean(), ground.trees(), threshold);
      spec.commandLine()
          .getOut()
          .print(
              tsv
                  ? ablation.tsv(ground.cases(), ground.clean(), injected)
                  : ablation.text(ground.cases(), ground.clean(), injected));
    } catch (CaseException e) {
      if (!options.defect().isEmpty()) {
        throw new ParameterException(spec.commandLine(), e.getMessage(), e);
      }
      spec.commandLine()
          .getOut()
          .print(RankedAblation.notMeasured(threshold, String.valueOf(e.getMessage()), tsv));
    }
  }

  record Options(
      Path directory,
      String defect,
      List<Path> roots,
      long seed,
      String format,
      List<String> arms) {}
}
