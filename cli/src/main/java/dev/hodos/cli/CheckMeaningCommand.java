package dev.hodos.cli;

import dev.hodos.adapter.http.JdkHttp;
import dev.hodos.adapter.json.FindingsJson;
import dev.hodos.adapter.json.PrecisionFile;
import dev.hodos.adapter.model.ModelDrivers;
import dev.hodos.check.Exemptions;
import dev.hodos.check.ModelCheck;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.model.Finding;
import dev.hodos.core.nav.ModelException;
import dev.hodos.core.port.Model;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Spec;

@Command(
    name = "meaning",
    description =
        "Asks the configured model whether requirements the deterministic gates leave undecided"
            + " contradict or duplicate each other; advisory until its precision is measured.",
    mixinStandardHelpOptions = true)
final class CheckMeaningCommand implements Callable<Integer> {

  @Mixin private final CheckOptions options = new CheckOptions();

  @Option(
      names = "--recall",
      description = "Seeds mutants of every requirement and prints the share the model finds.")
  private boolean recall;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    GateRun run = GateRun.of(spec, options.root(), Set.of("duplicates", "outcomes"));
    Navigation nav = run.configuration().nav();
    try {
      Model model =
          new ModelDrivers(System.getenv(), new JdkHttp())
              .model(nav)
              .orElseThrow(() ->
                  new ConfigurationException(
                      "the check `"
                          + ModelCheck.ID
                          + "` needs a model, and hodos.yml names none under the key `model`"));
      String name = nav.model().map(ModelSettings::name).orElseThrow();
      ModelCheck check =
          new ModelCheck(
              model,
              Duration.ofSeconds(nav.limits().seconds()),
              new ModelCheck.Calibration(
                  name, nav.advisory().meaning(), new PrecisionFile(options.root()).read()));
      if (recall) {
        ModelCheck.Recall found = check.recall(run.tree());
        spec.commandLine()
            .getOut()
            .printf(
                "%d of %d seeded mutants found by `%s`, prompt %s%n",
                found.found(), found.seeded(), name, ModelCheck.PROMPT);
        return 0;
      }
      GateResult result = check.run(run.tree(), run.kept());
      result.notices().forEach(spec.commandLine().getErr()::println);
      List<Finding> reported = new Exemptions(run.configuration().exempt()).keep(result.findings());
      if (options.format() == ReportFormat.JSON) {
        spec.commandLine().getOut().printf("%s", new FindingsJson().write(reported));
      } else {
        reported.forEach(finding -> spec.commandLine().getOut().println(finding.printed()));
      }
      return CheckRun.exit(reported);
    } catch (ConfigurationException | ModelException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }
}
