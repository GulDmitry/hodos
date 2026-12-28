package dev.hodos.cli;

import dev.hodos.adapter.nav.CaseReader;
import dev.hodos.adapter.nav.ThresholdFile;
import dev.hodos.cli.compose.BenchException;
import dev.hodos.cli.compose.Pool;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Ran;
import dev.hodos.core.nav.Threshold;
import dev.hodos.nav.Bench;
import dev.hodos.nav.Corpus;
import dev.hodos.nav.Rankings;
import dev.hodos.nav.Spend;
import dev.hodos.nav.SpendException;
import dev.hodos.nav.ablate.Ablation;
import dev.hodos.nav.ablate.RankedAblation;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.time.Duration;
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
      paramLabel = "<class>",
      description =
          "The defect class injected, as its threshold file names it; with --ranked, none names"
              + " every class that has a threshold file.")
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
      names = "--ranked",
      description =
          "Scores each arm's ranking on the clean and the injected tree, with no model: the"
              + " threshold names the metric, mrr or recall-at-10.")
  private boolean ranked;

  @Option(
      names = "--arms",
      split = ",",
      paramLabel = "<arms>",
      description = "With --ranked, the arms to rank by. Default: flat,search,neighbours.")
  private List<String> arms = List.of();

  @Option(
      names = "--format",
      defaultValue = "text",
      paramLabel = "<format>",
      description = "With --ranked, text or tsv. Default: ${DEFAULT-VALUE}.")
  private String format = "text";

  @Option(
      names = "--minutes",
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
    if (ranked) {
      return ranked();
    }
    if (minutes < LEAST || defect.isEmpty()) {
      throw new ParameterException(
          spec.commandLine(),
          "without `--ranked` the options `--defect` and `--minutes` (1 or more) are needed;"
              + " `--minutes` names "
              + minutes);
    }
    try {
      InjectedCorpora injection = new InjectedCorpora(defect, seed);
      Threshold threshold = thresholdFiles().read(defect);
      if (threshold.metric().ranked()) {
        throw new CaseException(
            "the metric `"
                + threshold.metric().key()
                + "` of the defect class `"
                + defect
                + "` is read from a ranking: use --ranked");
      }
      List<Indexing.Indexed> trees =
          roots.stream().map(root -> new Indexing(spec).index(root, false)).toList();
      Navigation nav = trees.getFirst().configuration().nav();
      Spend spend = spend(nav);
      List<Case> cases = new CaseReader().read(directory);
      Path stand = out == null ? roots.getFirst().resolve(".hodos/stand") : out;
      List<Corpus> clean = BenchCorpora.corpora(roots, trees, nav);
      List<Corpus> injected = injection.into(clean, trees, threshold);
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

  private Integer ranked() {
    boolean tsv = "tsv".equals(format);
    if (!tsv && !"text".equals(format)) {
      throw new ParameterException(spec.commandLine(), "Unknown format: " + format);
    }
    try {
      ThresholdFile files = thresholdFiles();
      List<String> defects = defect.isEmpty() ? files.defects() : List.of(defect);
      List<Arm> ranking =
          new RankedArms(spec)
              .of(arms.isEmpty() ? Rankings.ARMS.stream().map(Arm::label).toList() : arms);
      List<Indexing.Indexed> trees =
          roots.stream().map(root -> new Indexing(spec).index(root, false)).toList();
      Navigation nav = trees.getFirst().configuration().nav();
      List<String> names = BenchCorpora.names(roots);
      List<Corpus> clean =
          IntStream.range(0, roots.size())
              .mapToObj(at ->
                  BenchCorpora.corpus(names.get(at), roots.get(at), trees.get(at), nav, false))
              .toList();
      List<Case> cases = new CaseReader().read(directory);
      PrintWriter out = spec.commandLine().getOut();
      if (tsv) {
        out.print(RankedAblation.header());
      }
      for (String each : defects) {
        Threshold threshold = files.read(each);
        try {
          RankedAblation ablation = new RankedAblation(threshold, ranking);
          List<Corpus> injected = new InjectedCorpora(each, seed).into(clean, trees, threshold);
          out.print(
              tsv ? ablation.tsv(cases, clean, injected) : ablation.text(cases, clean, injected));
        } catch (CaseException e) {
          if (!defect.isEmpty()) {
            throw e;
          }
          spec.commandLine().getErr().printf("%s: not measured, %s%n", each, e.getMessage());
        }
      }
      out.flush();
    } catch (CaseException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
    return 0;
  }

  private ThresholdFile thresholdFiles() {
    return new ThresholdFile(
        thresholds == null ? roots.getFirst().resolve("stand/thresholds") : thresholds);
  }

  private Spend spend(Navigation nav) {
    if (nav.arms().stream().anyMatch(spec -> spec.arm() == Arm.HYBRID)) {
      throw new ParameterException(
          spec.commandLine(),
          "`nav ablate` refuses the arm `hybrid`: its vectors come from the clean tree alone");
    }
    return new Spend(new NavModels(spec).benched(nav), nav.spending());
  }

  private List<Ran> bench(
      Spend spend, Navigation nav, List<Case> cases, Path stored, List<Corpus> corpora) {
    Stand stand = new Stand(stored, nav.spending(), BenchCorpora.names(roots));
    stand.clear();
    return new Bench(spend, nav.limits(), HodosCommand.clockOf(spec))
        .run(
            BenchCorpora.benched(roots, corpora, nav),
            cases,
            nav.seeds(),
            new Pool(1, Duration.ofMinutes((long) minutes * GUARD), HodosCommand.clockOf(spec)),
            stand::store)
        .runs();
  }
}
