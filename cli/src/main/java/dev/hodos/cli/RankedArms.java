package dev.hodos.cli;

import dev.hodos.core.nav.Arm;
import dev.hodos.nav.Rankings;
import java.util.List;
import java.util.Locale;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

record RankedArms(CommandSpec spec) {

  List<Arm> of(List<String> names) {
    return names.stream().map(this::arm).toList();
  }

  private Arm arm(String name) {
    return Rankings.arms().stream()
        .filter(each -> each.label().equals(name.toLowerCase(Locale.ROOT)))
        .findFirst()
        .orElseThrow(() ->
            new ParameterException(
                spec.commandLine(),
                "No ranking for the arm "
                    + name
                    + "; the arms rank: "
                    + Rankings.arms().stream().map(Arm::label).toList()));
  }
}
