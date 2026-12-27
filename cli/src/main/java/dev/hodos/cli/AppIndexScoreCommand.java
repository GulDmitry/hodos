package dev.hodos.cli;

import dev.hodos.adapter.appindex.AppIndexResults;
import dev.hodos.core.nav.CaseException;
import dev.hodos.nav.AppIndexScore;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "score",
    description =
        "Scores a results table of app index runs: each arm's pass rate, tokens and steps, and the"
            + " paired difference to the first arm; hodos runs no agent and calls no model.",
    mixinStandardHelpOptions = true)
final class AppIndexScoreCommand implements Callable<Integer> {

  @Parameters(
      index = "0",
      paramLabel = "<results>",
      description =
          "The TSV with the columns " + "`case`, `arm`, `seed`, `passed`, `tokens`, `steps`" + ".")
  private Path results;

  @Option(
      names = "--ceiling",
      required = true,
      paramLabel = "<tokens>",
      description = "The token ceiling of a run; a run past it counts as failed.")
  private int ceiling;

  @Option(names = "--private", description = "Print totals only, no task id.")
  private boolean totalsOnly;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    try {
      AppIndexScore score = new AppIndexScore(new AppIndexResults().read(results), ceiling);
      spec.commandLine().getOut().printf("%s", totalsOnly ? score.totals() : score.text());
      return 0;
    } catch (CaseException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }
}
