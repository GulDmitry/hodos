package dev.hodos.cli;

import dev.hodos.adapter.index.ConcernIdsFile;
import dev.hodos.adapter.index.ConcernWords;
import dev.hodos.adapter.nav.CaseReader;
import dev.hodos.cli.compose.BenchException;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.cli.compose.Pool;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.config.Spending;
import dev.hodos.core.index.Dense;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.port.Model;
import dev.hodos.nav.ArmTools;
import dev.hodos.nav.Bench;
import dev.hodos.nav.Benched;
import dev.hodos.nav.Corpus;
import dev.hodos.nav.Spend;
import dev.hodos.nav.SpendException;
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
    name = "bench",
    description =
        "Runs every case under every configured arm and seed, and prints each arm's means and its"
            + " paired difference to the first arm.",
    mixinStandardHelpOptions = true)
final class NavBenchCommand implements Callable<Integer> {

  private static final int GUARD = 3;
  private static final int LEAST = 1;

  @Parameters(index = "0", paramLabel = "<cases>", description = "The directory of the cases.")
  private Path directory;

  @Option(
      names = "--tree",
      paramLabel = "<directory>",
      description =
          "A corpus, named by its folder; repeatable. The first holds the configuration and runs"
              + " the cases of a corpus not named. Default `.`.")
  private List<Path> roots = List.of(Path.of("."));

  @Option(
      names = "--minutes",
      required = true,
      paramLabel = "<minutes>",
      description = "The minutes the bench is expected to take; it stops at three times them.")
  private int minutes;

  @Option(
      names = "--parallel",
      defaultValue = "1",
      paramLabel = "<runs>",
      description = "The runs at once. Default: ${DEFAULT-VALUE}.")
  private int parallel;

  @Option(
      names = "--out",
      paramLabel = "<directory>",
      description =
          "Where transcripts and the run log go; default `.hodos/stand` in the first tree.")
  private @Nullable Path out;

  @Option(
      names = "--cases",
      split = ",",
      paramLabel = "<ids>",
      description = "Only the cases of these ids.")
  private List<String> only = List.of();

  @Option(
      names = "--model",
      paramLabel = "<directory>",
      description =
          "A folder whose hodos.yml names a model and its price, run in place of the first"
              + " tree's; repeatable, each model's transcripts and log under the folder's name.")
  private List<Path> models = List.of();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    least("--minutes", minutes);
    least("--parallel", parallel);
    List<Indexing.Indexed> trees =
        roots.stream().map(root -> new Indexing(spec).index(root, false)).toList();
    Navigation first = trees.getFirst().configuration().nav();
    spec.commandLine()
        .getOut()
        .printf(
            "expected %d minutes; the hang guard stops the bench at %d%n",
            minutes, minutes * GUARD);
    Path stands = out == null ? roots.getFirst().resolve(".hodos/stand") : out;
    try {
      List<Case> cases = NavRunCommand.chosen(new CaseReader().read(directory), only, spec);
      if (models.isEmpty()) {
        bench(trees, cases, first, stands);
      }
      for (Path folder : models) {
        bench(
            trees,
            cases,
            modelled(first, folder),
            stands.resolve(names(List.of(folder)).getFirst()));
      }
    } catch (CaseException | ConfigurationException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    } catch (SpendException | BenchException e) {
      spec.commandLine().getErr().printf("%s%n", e.getMessage());
      return 1;
    }
    return 0;
  }

  private static Navigation modelled(Navigation first, Path folder) {
    Navigation model = new ConfigurationAssembly().configuration(folder).nav();
    return new Navigation(
        first.limits(),
        model.model(),
        first.embedding(),
        first.corpus(),
        first.arms(),
        first.seeds(),
        new Spending(
            model.spending().inputPrice(),
            model.spending().outputPrice(),
            first.spending().callCeiling(),
            first.spending().runCeiling(),
            model.spending().cacheWriteWeight(),
            model.spending().cacheReadWeight()),
        first.advisory());
  }

  private void bench(List<Indexing.Indexed> trees, List<Case> cases, Navigation nav, Path into) {
    List<Benched> benched = benched(roots, corpora(roots, trees, nav), nav);
    Model model = new NavModels(spec).benched(nav);
    Stand stand = new Stand(into, nav.spending(), benched.stream().map(Benched::corpus).toList());
    stand.clear();
    String report =
        new Bench(new Spend(model, nav.spending()), nav.limits(), HodosCommand.clockOf(spec))
            .run(
                benched,
                cases,
                nav.seeds(),
                new Pool(
                    parallel,
                    Duration.ofMinutes((long) minutes * GUARD),
                    HodosCommand.clockOf(spec)),
                stand::store)
            .text();
    spec.commandLine().getOut().printf("%s", report);
  }

  private void least(String option, int value) {
    if (value < LEAST) {
      throw new ParameterException(
          spec.commandLine(), "the option `" + option + "` needs 1 or more, and names " + value);
    }
  }

  static List<Corpus> corpora(List<Path> roots, List<Indexing.Indexed> trees, Navigation nav) {
    List<String> names = names(roots);
    return IntStream.range(0, trees.size())
        .mapToObj(at ->
            corpus(
                names.get(at),
                roots.get(at),
                trees.get(at),
                nav,
                nav.arms().stream().anyMatch(spec -> spec.arm() == Arm.HYBRID)))
        .toList();
  }

  static Corpus corpus(
      String name, Path root, Indexing.Indexed tree, Navigation nav, boolean hybrid) {
    Dense dense = hybrid ? tree.reading().dense() : Dense.off();
    return new Corpus(
        name,
        tree.index(),
        tree.tree(),
        tree.configuration().caps(),
        tree.configuration().reach().index().stream().findFirst(),
        () -> dense,
        tree.summaries(),
        new Corpus.Concern(
            nav.corpus().concernIds().flatMap(named -> new ConcernIdsFile(root, named).read()),
            ConcernWords.rule()));
  }

  static List<Benched> benched(List<Path> roots, List<Corpus> corpora, Navigation nav) {
    List<String> names = names(roots);
    return IntStream.range(0, roots.size())
        .mapToObj(at ->
            new Benched(
                names.get(at),
                nav.arms().stream().map(arm -> new ArmTools(arm, served(corpora, at))).toList()))
        .toList();
  }

  private static List<Corpus> served(List<Corpus> corpora, int home) {
    return IntStream.concat(
            IntStream.of(home), IntStream.range(0, corpora.size()).filter(at -> at != home))
        .mapToObj(corpora::get)
        .toList();
  }

  static List<String> names(List<Path> roots) {
    return roots.stream()
        .map(root -> String.valueOf(root.toAbsolutePath().normalize().getFileName()))
        .toList();
  }
}
