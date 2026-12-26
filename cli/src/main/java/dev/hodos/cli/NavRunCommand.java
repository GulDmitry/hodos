package dev.hodos.cli;

import dev.hodos.adapter.json.NavReportJson;
import dev.hodos.adapter.nav.CaseReader;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Transcript;
import dev.hodos.nav.ArmTools;
import dev.hodos.nav.Corpus;
import dev.hodos.nav.NavRun;
import dev.hodos.nav.Report;
import dev.hodos.nav.Scorer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.InstantSource;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.stream.IntStream;
import picocli.CommandLine.Command;
import picocli.CommandLine.ITypeConverter;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;
import picocli.CommandLine.TypeConversionException;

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
      converter = ArmLabel.class,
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
                  new Corpus(
                      NavBenchCommand.names(List.of(root)).getFirst(),
                      indexed.index(),
                      indexed.tree(),
                      configuration.caps(),
                      configuration.reach().index().stream().findFirst(),
                      indexed.reading()::dense)));
      List<Transcript> runs =
          new NavRun(
                  new NavModels(spec).model(arm, configuration.nav(), cases),
                  configuration.nav().limits(),
                  InstantSource.system())
              .run(tools, cases);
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
                  ? new NavReportJson().write(report.rows(), report.totals())
                  : report.text());
    } catch (CaseException | ConfigurationException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
    return 0;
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

  static final class ArmLabel implements ITypeConverter<Arm> {
    @Override
    public Arm convert(String value) {
      return Arrays.stream(Arm.values())
          .filter(each -> each.label().equalsIgnoreCase(value))
          .findFirst()
          .orElseThrow(() ->
              new TypeConversionException(
                  "expected one of "
                      + Arrays.stream(Arm.values()).map(Arm::label).toList()
                      + " but was '"
                      + value
                      + "'"));
    }
  }
}
