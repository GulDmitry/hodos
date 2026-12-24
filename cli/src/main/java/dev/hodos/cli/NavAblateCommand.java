package dev.hodos.cli;

import dev.hodos.adapter.nav.CaseReader;
import dev.hodos.adapter.nav.ThresholdFile;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Ran;
import dev.hodos.core.nav.Threshold;
import dev.hodos.nav.Bench;
import dev.hodos.nav.Corpus;
import dev.hodos.nav.Spend;
import dev.hodos.nav.SpendException;
import dev.hodos.nav.ablate.Ablation;
import dev.hodos.nav.ablate.Injection;
import dev.hodos.nav.ablate.Injectors;
import java.nio.file.Path;
import java.time.Duration;
import java.time.InstantSource;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.stream.IntStream;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "ablate",
    description =
        "Injects one defect class into every corpus, runs the bench on the clean and the injected"
            + " trees, and prints each arm's paired change against the threshold written before.",
    mixinStandardHelpOptions = true)
final class NavAblateCommand implements Callable<Integer> {

  private static final int GUARD = 3;
  private static final int LEAST = 1;

  @Parameters(index = "0", paramLabel = "<cases>", description = "The directory of the cases.")
  private Path directory;

  @Option(
      names = "--defect",
      required = true,
      paramLabel = "<class>",
      description = "The defect class injected, as its threshold file names it.")
  private String defect = "";

  @Option(
      names = "--tree",
      paramLabel = "<directory>",
      description = "A clean corpus, named by its folder; repeatable. Default `.`.")
  private List<Path> roots = List.of(Path.of("."));

  @Option(
      names = "--thresholds",
      paramLabel = "<directory>",
      description = "The threshold files; default `stand/thresholds` in the first tree.")
  private @Nullable Path thresholds;

  @Option(
      names = "--seed",
      defaultValue = "1",
      paramLabel = "<seed>",
      description = "The seed choosing what is injected. Default: ${DEFAULT-VALUE}.")
  private long seed;

  @Option(
      names = "--minutes",
      required = true,
      paramLabel = "<minutes>",
      description =
          "The minutes both benches are expected to take; each stops at three times them.")
  private int minutes;

  @Option(
      names = "--out",
      paramLabel = "<directory>",
      description = "Where transcripts and run logs go; default `.hodos/stand` in the first tree.")
  private @Nullable Path out;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    if (minutes < LEAST) {
      throw new ParameterException(
          spec.commandLine(), "the option `--minutes` needs 1 or more, and names " + minutes);
    }
    try {
      Injection injection =
          new Injection(Injectors.named(defect), new ConfigurationAssembly().mutator(), seed);
      Threshold threshold =
          new ThresholdFile(
                  thresholds == null ? roots.getFirst().resolve("stand/thresholds") : thresholds)
              .read(defect);
      List<Indexing.Indexed> trees =
          roots.stream().map(root -> new Indexing(spec).index(root, false)).toList();
      Navigation nav = trees.getFirst().configuration().nav();
      Spend spend = spend(trees.getFirst(), nav);
      List<Case> cases = new CaseReader().read(directory);
      Path stand = out == null ? roots.getFirst().resolve(".hodos/stand") : out;
      List<Corpus> clean = trees.stream().map(tree -> NavBenchCommand.corpus(tree, nav)).toList();
      List<String> names = NavBenchCommand.names(roots);
      List<Corpus> injected =
          IntStream.range(0, trees.size())
              .mapToObj(at ->
                  injection.into(
                      clean.get(at), trees.get(at).summaries(), names.get(at), threshold.rate()))
              .toList();
      List<Ran> cleanRuns = bench(spend, nav, cases, stand.resolve("clean"), clean);
      List<Ran> injectedRuns = bench(spend, nav, cases, stand.resolve(defect), injected);
      spec.commandLine()
          .getOut()
          .printf(
              "%s",
              new Ablation(threshold, nav.arms(), cleanRuns, injectedRuns, spend.spent()).text());
    } catch (CaseException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    } catch (SpendException | BenchException e) {
      spec.commandLine().getErr().printf("%s%n", e.getMessage());
      return 1;
    }
    return 0;
  }

  private Spend spend(Indexing.Indexed first, Navigation nav) {
    if (nav.arms().contains(Arm.HYBRID)) {
      throw new ParameterException(
          spec.commandLine(),
          "`nav ablate` refuses the arm `hybrid`: its vectors come from the clean tree alone");
    }
    return new Spend(
        new NavModels(spec)
            .model(
                nav.arms().stream().filter(arm -> arm != Arm.ORACLE).findFirst().orElse(Arm.ORACLE),
                first.configuration(),
                List.of()),
        nav.spending());
  }

  private List<Ran> bench(
      Spend spend, Navigation nav, List<Case> cases, Path stored, List<Corpus> corpora) {
    Stand stand = new Stand(stored, nav.spending(), NavBenchCommand.names(roots));
    stand.clear();
    return new Bench(spend, nav.limits(), InstantSource.system())
        .run(
            NavBenchCommand.benched(roots, corpora, nav),
            cases,
            nav.seeds(),
            new Pool(1, Duration.ofMinutes((long) minutes * GUARD), InstantSource.system()),
            stand::store)
        .runs();
  }
}
