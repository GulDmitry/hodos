package dev.hodos.cli;

import dev.hodos.adapter.http.JdkHttp;
import dev.hodos.adapter.model.ModelDrivers;
import dev.hodos.check.Exemptions;
import dev.hodos.check.KeptVerdicts;
import dev.hodos.check.ModelCheck;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.GateRun;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.ModelException;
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
    CacheAssembly cache = options.cache();
    GateRun run =
        GateRun.of(
            spec,
            HodosCommand.root(spec).hosting(),
            options.root(),
            Set.of("duplicates", "outcomes"),
            cache);
    Navigation nav = run.configuration().nav();
    try {
      Model model =
          new ModelDrivers(System.getenv(), new JdkHttp(), HodosCommand.clockOf(spec))
              .model(nav)
              .orElseThrow(() ->
                  new ConfigurationException(
                      "the check `"
                          + ModelCheck.ID
                          + "` needs a model, and hodos.yml names none under the key `model`"));
      String name = nav.model().map(ModelSettings::name).orElseThrow();
      ModelCheck check =
          new ModelCheck(
              new KeptVerdicts(model, cache.cache(), name),
              Duration.ofSeconds(nav.limits().seconds()),
              new ModelCheck.Calibration(
                  name,
                  nav.advisory().meaning(),
                  run.configuration().gating(),
                  options.precision().read()));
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
      cache.finish();
      result.notices().forEach(spec.commandLine().getErr()::println);
      List<Finding> reported = new Exemptions(run.configuration().exempt()).keep(result.findings());
      new CheckRun(spec, options).print(reported);
      return CheckRun.exit(reported);
    } catch (ConfigurationException | ModelException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }
}
