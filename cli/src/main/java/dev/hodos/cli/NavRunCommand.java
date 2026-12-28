package dev.hodos.cli;

import dev.hodos.adapter.nav.CaseReader;
import dev.hodos.adapter.nav.NavReportJson;
import dev.hodos.adapter.nav.TranscriptFile;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Transcript;
import dev.hodos.core.port.Usage;
import dev.hodos.nav.ArmTools;
import dev.hodos.nav.NavRun;
import dev.hodos.nav.Report;
import dev.hodos.nav.Scorer;
import dev.hodos.nav.Spend;
import dev.hodos.nav.SpendException;
import java.nio.file.Files;
import java.nio.file.Path;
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
    name = "run",
    description = "Runs cases under one arm and prints each case's score and the totals.",
    mixinStandardHelpOptions = true)
final class NavRunCommand implements Callable<Integer> {

  @Parameters(
      index = "0",
      paramLabel = "<cases>",
      description = "The directory of the cases: every `*.yml` file under it.")
  private Path directory;

  @Option(names = "--tree", paramLabel = "<directory>", description = "The tree; default `.`.")
  private Path root = Path.of(".");

  @Option(
      names = "--cases",
      split = ",",
      paramLabel = "<ids>",
      description = "Only the cases of these ids.")
  private List<String> only = List.of();

  @Option(
      names = "--arm",
      defaultValue = "flat",
      paramLabel = "<arm>",
      description =
          "raw, own, flat, search, neighbours, oracle, one-index, two-layers or per-context."
              + " Default: ${DEFAULT-VALUE}.")
  private Arm arm = Arm.FLAT;

  @Option(
      names = "--format",
      defaultValue = "human",
      paramLabel = "<format>",
      description = "human: one line per case; json: one JSON document. Default: ${DEFAULT-VALUE}.")
  private ReportFormat format = ReportFormat.HUMAN;

  @Option(
      names = "--out",
      paramLabel = "<directory>",
      description =
          "Stores each run's transcript under this folder, in a folder named for the tree, for"
              + " `nav score --against`.")
  private @Nullable Path out;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    ReportFormat chosen = format.withoutFindings(spec.commandLine());
    Indexing.Indexed indexed = new Indexing(spec).index(root, false);
    if (!Files.isDirectory(directory)) {
      throw new ParameterException(spec.commandLine(), "No directory of cases: " + directory);
    }
    Configuration configuration = indexed.configuration();
    try {
      List<Case> cases = chosen(new CaseReader().read(directory), only, spec);
      ArmTools tools =
          new ArmTools(
              ArmSpec.of(arm),
              List.of(
                  BenchCorpora.corpus(
                      BenchCorpora.names(List.of(root)).getFirst(),
                      root,
                      indexed,
                      configuration.nav(),
                      arm == Arm.HYBRID)));
      Spend spend =
          new Spend(
              new NavModels(spec).model(arm, configuration.nav(), cases),
              configuration.nav().spending());
      List<Transcript> runs =
          new NavRun(spend, configuration.nav().limits(), HodosCommand.clockOf(spec))
              .run(tools, cases);
      if (spend.past().isPresent()) {
        spec.commandLine().getErr().printf("%s%n", spend.past().orElseThrow());
        return 1;
      }
      if (out != null) {
        String corpus = BenchCorpora.names(List.of(root)).getFirst();
        TranscriptFile files = new TranscriptFile();
        runs.forEach(run ->
            files.write(
                out.resolve(corpus).resolve(run.caseId() + "." + run.spec().label() + ".json"),
                run));
      }
      Scorer scorer = new Scorer();
      Report report =
          new Report(
              IntStream.range(0, cases.size())
                  .mapToObj(each -> scorer.score(cases.get(each), runs.get(each)))
                  .toList());
      spec.commandLine()
          .getOut()
          .printf(
              "%s",
              chosen == ReportFormat.JSON
                  ? new NavReportJson().write(report.rows(), report.totals(), spent(runs))
                  : report.text());
    } catch (CaseException | ConfigurationException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    } catch (SpendException e) {
      spec.commandLine().getErr().printf("%s%n", e.getMessage());
      return 1;
    }
    return 0;
  }

  private static Usage spent(List<Transcript> runs) {
    return new Usage(
        runs.stream().mapToInt(run -> run.usage().inputTokens()).sum(),
        runs.stream().mapToInt(run -> run.usage().outputTokens()).sum(),
        runs.stream().mapToInt(run -> run.usage().cacheWritten()).sum(),
        runs.stream().mapToInt(run -> run.usage().cacheRead()).sum());
  }

  static List<Case> chosen(List<Case> read, List<String> only, CommandSpec spec) {
    List<String> ids = read.stream().map(Case::id).toList();
    only.stream()
        .filter(id -> !ids.contains(id))
        .findFirst()
        .ifPresent(id -> {
          throw new ParameterException(spec.commandLine(), "no case has the id `" + id + "`");
        });
    return only.isEmpty() ? read : read.stream().filter(each -> only.contains(each.id())).toList();
  }
}
