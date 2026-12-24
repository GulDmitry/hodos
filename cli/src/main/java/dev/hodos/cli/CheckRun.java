package dev.hodos.cli;

import dev.hodos.adapter.json.BaselineFile;
import dev.hodos.adapter.json.FindingsJson;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.check.Baseline;
import dev.hodos.check.Exemptions;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.BaselineStore;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

final class CheckRun {

  private final CommandSpec spec;
  private final CheckOptions options;

  CheckRun(CommandSpec spec, CheckOptions options) {
    this.spec = spec;
    this.options = options;
  }

  int run(Set<String> selected, boolean freeze) {
    Path root = options.root();
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
    try {
      return run(root, selected, freeze);
    } catch (ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  private int run(Path root, Set<String> selected, boolean freeze) {
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    Configuration configuration = assembly.configuration(root);
    ProfileReader reader = assembly.reader(root, configuration);
    SpecTree tree =
        assembly.coded(
            root,
            configuration,
            assembly.tree(root, reader),
            assembly.symbols(root, configuration));
    List<Gate> gates = assembly.gates(root, configuration, reader).select(selected);
    List<Finding> found = new ArrayList<>();
    Set<String> notices = new LinkedHashSet<>();
    for (Gate gate : gates) {
      GateResult result = gate.run(tree);
      found.addAll(result.findings());
      notices.addAll(result.notices());
    }
    notices.forEach(spec.commandLine().getErr()::println);
    List<Finding> kept = new Exemptions(configuration.exempt()).keep(found);
    BaselineStore baseline = new BaselineFile(root);
    if (freeze) {
      baseline.write(
          kept.stream().filter(finding -> !finding.advisory()).map(Finding::frozen).toList());
      return 0;
    }
    List<Finding> reported =
        new Baseline(baseline.read())
            .judge(kept, gates.stream().map(Gate::id).collect(Collectors.toSet()));
    if (options.format() == ReportFormat.JSON) {
      spec.commandLine().getOut().printf("%s", new FindingsJson().write(reported));
    } else {
      reported.forEach(finding ->
          spec.commandLine()
              .getOut()
              .printf(
                  "%s:%d: %s [%s%s]%n",
                  finding.path(),
                  finding.line(),
                  finding.message(),
                  finding.gate(),
                  finding.advisory() ? ", advisory" : ""));
    }
    return reported.stream().allMatch(Finding::advisory) ? 0 : 1;
  }
}
