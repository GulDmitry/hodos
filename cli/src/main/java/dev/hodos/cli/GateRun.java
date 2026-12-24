package dev.hodos.cli;

import dev.hodos.adapter.advise.MeasurementRecords;
import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.java.JavaSymbols;
import dev.hodos.adapter.json.BaselineFile;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.advise.Advice;
import dev.hodos.advise.Recommenders;
import dev.hodos.check.Baseline;
import dev.hodos.check.Exemptions;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

record GateRun(
    Path root,
    Configuration configuration,
    SpecTree tree,
    List<Gate> gates,
    List<Finding> kept,
    CachedGates cached) {

  GateRun {
    gates = List.copyOf(gates);
    kept = List.copyOf(kept);
  }

  static GateRun of(CommandSpec spec, Path root, Set<String> selected, CacheAssembly cache) {
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
    try {
      ConfigurationAssembly assembly = new ConfigurationAssembly();
      Configuration configuration = assembly.configuration(root);
      ProfileReader reader = assembly.reader(root, configuration);
      DirectoryTree files = assembly.tree(root, reader);
      JavaSymbols symbols = assembly.symbols(root, configuration, cache.declaredTypes());
      SpecTree tree = assembly.coded(root, configuration, files, symbols);
      CachedGates cached =
          cache.gates(root, configuration, assembly.sources(root, configuration, files, symbols));
      List<Gate> gates = assembly.gates(root, configuration, reader).select(selected);
      List<GateResult> results = cached.run(gates, tree, selected.isEmpty());
      results.stream()
          .flatMap(result -> result.notices().stream())
          .collect(Collectors.toCollection(LinkedHashSet::new))
          .forEach(spec.commandLine().getErr()::println);
      List<Finding> found = results.stream().flatMap(result -> result.findings().stream()).toList();
      return new GateRun(
          root,
          configuration,
          tree,
          gates,
          new Exemptions(configuration.exempt()).keep(found),
          cached);
    } catch (ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  List<Finding> reported(CommandSpec spec) {
    try {
      return new Baseline(new BaselineFile(root).read())
          .judge(kept, gates.stream().map(Gate::id).collect(Collectors.toSet()));
    } catch (ConfigurationException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  // Frozen findings are kept: a baseline is debt, and advice on clearing it is what it lacks.
  List<Recommendation> advice() {
    Exemptions exemptions = new Exemptions(configuration.exempt());
    return cached.advice(
        kept,
        () ->
            new Advice(
                    Recommenders.all(exemptions::exempt, configuration.reach().index()),
                    new MeasurementRecords(Thread.currentThread().getContextClassLoader())::of)
                .recommend(tree, kept));
  }
}
