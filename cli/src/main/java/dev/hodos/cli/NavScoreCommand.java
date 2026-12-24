package dev.hodos.cli;

import dev.hodos.adapter.nav.CaseReader;
import dev.hodos.adapter.nav.TranscriptFile;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Transcript;
import dev.hodos.nav.Bench;
import dev.hodos.nav.Report;
import dev.hodos.nav.Scorer;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.function.Function;
import java.util.stream.Collectors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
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

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    try {
      Map<String, Case> byId =
          new CaseReader()
              .read(cases).stream().collect(Collectors.toMap(Case::id, Function.identity()));
      Scorer scorer = new Scorer();
      Report report =
          new Report(
              new TranscriptFile()
                  .read(transcripts).entrySet().stream()
                      .map(stored -> {
                        Transcript transcript = stored.getValue();
                        return scorer.score(
                            Bench.asRun(asked(byId, transcript), corpus(stored.getKey())),
                            transcript);
                      })
                      .toList());
      spec.commandLine().getOut().printf("%s", report.text());
    } catch (CaseException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
    return 0;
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
