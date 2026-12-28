package dev.hodos.cli;

import dev.hodos.adapter.nav.CaseReader;
import dev.hodos.adapter.nav.TranscriptFile;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Transcript;
import dev.hodos.nav.Bench;
import dev.hodos.nav.Comparison;
import dev.hodos.nav.Comparison.Measured;
import dev.hodos.nav.ComparisonException;
import dev.hodos.nav.Report;
import dev.hodos.nav.Scorer;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "score",
    description = "Scores stored transcripts against their cases; no model is called.",
    mixinStandardHelpOptions = true)
final class NavScoreCommand implements Callable<Integer> {

  @Parameters(index = "0", paramLabel = "<cases>", description = "The directory of the cases.")
  private Path cases;

  @Parameters(
      index = "1",
      paramLabel = "<transcripts>",
      description = "The directory of the transcripts: every `*.json` file under it.")
  private Path transcripts;

  @Option(
      names = "--model",
      paramLabel = "<directory>",
      description =
          "The folder whose hodos.yml holds the cache weights the billed tokens use; none weighs"
              + " every input token once.")
  private @Nullable Path model;

  @Option(
      names = "--against",
      paramLabel = "<runs>",
      description =
          "The transcripts of the plain baseline (arm `raw`) over the same cases: prints the three"
              + " metrics of the arm in <transcripts> against it.")
  private @Nullable Path against;

  @Option(
      names = "--stronger",
      paramLabel = "<runs>",
      description =
          "The transcripts of the baseline on a stronger model, for the weaker-model metric; needs"
              + " --against. Without it that metric reads unmeasured.")
  private @Nullable Path stronger;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    if (against == null && stronger != null) {
      throw new ParameterException(spec.commandLine(), "--stronger needs --against");
    }
    try {
      Map<String, Case> byId =
          new CaseReader()
              .read(cases).stream().collect(Collectors.toMap(Case::id, Function.identity()));
      Scorer scorer = new Scorer();
      Map<Path, Transcript> read = new TranscriptFile().read(transcripts);
      Report report =
          new Report(
              read.entrySet().stream()
                  .map(stored -> {
                    Transcript transcript = stored.getValue();
                    return scorer.score(
                        Bench.asRun(asked(byId, transcript), corpus(stored.getKey())), transcript);
                  })
                  .toList());
      spec.commandLine().getOut().printf("%s", report.text());
      Spending spending = model == null ? none() : weights(model);
      Map<String, Double> billed = new TreeMap<>();
      read.values()
          .forEach(transcript ->
              billed.merge(
                  transcript.spec().label(), scorer.billed(transcript, spending), Double::sum));
      billed.forEach(
          (arm, tokens) -> spec.commandLine().getOut().printf("%s: %.0f billed\n", arm, tokens));
      if (against != null) {
        spec.commandLine()
            .getOut()
            .printf(
                "%s",
                Comparison.of(
                        measured(transcripts, byId, spending),
                        measured(against, byId, spending),
                        Optional.ofNullable(stronger).map(runs -> measured(runs, byId, spending)))
                    .text());
      }
    } catch (CaseException | ConfigurationException | ComparisonException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
    return 0;
  }

  private static List<Measured> measured(Path folder, Map<String, Case> byId, Spending spending) {
    Scorer scorer = new Scorer();
    return new TranscriptFile()
        .read(folder).entrySet().stream()
            .map(stored -> {
              Transcript transcript = stored.getValue();
              return new Measured(
                  transcript.spec().label(),
                  scorer.score(
                      Bench.asRun(asked(byId, transcript), corpus(stored.getKey())), transcript),
                  scorer.billed(transcript, spending));
            })
            .toList();
  }

  private static Spending none() {
    return new Spending(
        OptionalDouble.empty(),
        OptionalDouble.empty(),
        OptionalDouble.empty(),
        OptionalDouble.empty());
  }

  private static Spending weights(Path folder) {
    return new ConfigurationAssembly().configuration(folder).nav().spending();
  }

  private static String corpus(Path file) {
    return Optional.ofNullable(file.toAbsolutePath().normalize().getParent())
        .map(Path::getFileName)
        .map(String::valueOf)
        .orElse("");
  }

  private static Case asked(Map<String, Case> byId, Transcript transcript) {
    Case asked = byId.get(transcript.caseId());
    if (asked == null) {
      throw new CaseException(
          "the transcript of case `" + transcript.caseId() + "` has no case under the cases");
    }
    return asked;
  }
}
