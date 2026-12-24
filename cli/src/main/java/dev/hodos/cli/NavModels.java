package dev.hodos.cli;

import dev.hodos.adapter.http.JdkHttp;
import dev.hodos.adapter.model.ModelDrivers;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.port.Model;
import dev.hodos.nav.Oracle;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

final class NavModels {

  private final CommandSpec spec;

  NavModels(CommandSpec spec) {
    this.spec = spec;
  }

  Model model(Arm arm, Configuration configuration, List<Case> cases) {
    if (arm == Arm.ORACLE) {
      return new Oracle(cases);
    }
    Optional<Model> configured;
    try {
      configured = new ModelDrivers(System.getenv(), new JdkHttp()).model(configuration.nav());
    } catch (ConfigurationException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
    return configured.orElseThrow(() ->
        new ParameterException(
            spec.commandLine(),
            "the arm `"
                + arm.name().toLowerCase(Locale.ROOT)
                + "` needs a model, and hodos.yml names none under the key `model`"));
  }
}
