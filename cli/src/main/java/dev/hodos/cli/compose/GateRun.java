package dev.hodos.cli.compose;

import dev.hodos.adapter.advise.MeasurementRecords;
import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.filesystem.GitRevisions;
import dev.hodos.adapter.filesystem.RevisionException;
import dev.hodos.adapter.java.JavaSymbols;
import dev.hodos.adapter.json.BaselineFile;
import dev.hodos.adapter.json.StampsFile;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.advise.Advice;
import dev.hodos.advise.Recommenders;
import dev.hodos.check.Baseline;
import dev.hodos.check.Exemptions;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

public record GateRun(
    Path root,
    Configuration configuration,
    SpecTree tree,
    List<Gate> gates,
    List<Finding> kept,
    CachedGates cached) {

  public GateRun {
    gates = List.copyOf(gates);
    kept = List.copyOf(kept);
  }

  public static GateRun of(
      CommandSpec spec, Hosting hosting, Path root, Set<String> selected, CacheAssembly cache) {
    return of(spec, hosting, root, selected, cache, Optional.empty());
  }

  public static GateRun of(
      CommandSpec spec,
      Hosting hosting,
      Path root,
      Set<String> selected,
      CacheAssembly cache,
      Optional<String> since) {
    return of(spec, hosting, root, selected, cache, since, Locations.none());
  }

  public static GateRun of(
      CommandSpec spec,
      Hosting hosting,
      Path root,
      Set<String> selected,
      CacheAssembly cache,
      Optional<String> since,
      Locations locations) {
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
    try {
      ConfigurationAssembly assembly = new ConfigurationAssembly();
      Configuration configuration = assembly.configuration(root, locations.configFile(root));
      ProfileReader reader = assembly.reader(root, configuration);
      DirectoryTree files = assembly.tree(root, reader);
      JavaSymbols symbols = assembly.symbols(root, configuration, cache.declaredTypes());
      SpecTree tree = assembly.coded(root, configuration, files, symbols);
      Optional<Path> earlier = since.map(new GitRevisions(root)::tree);
      CachedGates cached =
          cache.gates(
              root,
              configuration,
              assembly.sources(root, configuration, files, symbols),
              earlier.map(folder -> folder.getFileName().toString()).orElse(""));
      Progress progress = hosting.progress();
      progress.start();
      List<Gate> gates =
          Stream.concat(
                  assembly
                      .gates(root, configuration, reader)
                      .select(selected, hosting.programs())
                      .stream(),
                  new ChangeGates(
                          earlier.map(folder ->
                              new RevisionAssembly().revision(folder, cache.declaredTypes())),
                          symbols,
                          configuration.gating(),
                          new StampsFile(root),
                          new Exemptions(configuration.exempt()))
                      .select(selected).stream())
              .toList();
      List<GateResult> results = cached.run(progress.around(gates), tree, selected.isEmpty());
      progress.finish();
      results.stream()
          .flatMap(result -> result.notices().stream())
          .distinct()
          .forEach(spec.commandLine().getErr()::println);
      List<Finding> found = results.stream().flatMap(result -> result.findings().stream()).toList();
      return new GateRun(
          root,
          configuration,
          tree,
          gates,
          new Exemptions(configuration.exempt()).keep(found),
          cached);
    } catch (RevisionException | ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  public List<Finding> reported(CommandSpec spec) {
    try {
      return new Baseline(new BaselineFile(root).read())
          .judge(kept, gates.stream().map(Gate::id).collect(Collectors.toSet()));
    } catch (ConfigurationException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  // Frozen findings are kept: a baseline is debt, and advice on clearing it is what it lacks.
  public List<Recommendation> advice() {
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
