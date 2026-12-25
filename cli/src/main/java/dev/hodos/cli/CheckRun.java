package dev.hodos.cli;

import dev.hodos.adapter.json.BaselineFile;
import dev.hodos.adapter.json.FindingsJson;
import dev.hodos.adapter.json.StampsFile;
import dev.hodos.adapter.sarif.FindingsSarif;
import dev.hodos.core.change.Stamps;
import dev.hodos.core.model.Finding;
import java.util.List;
import java.util.Set;
import picocli.CommandLine.Model.CommandSpec;

final class CheckRun {

  private final CommandSpec spec;
  private final CheckOptions options;

  CheckRun(CommandSpec spec, CheckOptions options) {
    this.spec = spec;
    this.options = options;
  }

  int run(Set<String> selected, boolean freeze) {
    return run(selected, freeze, false);
  }

  int run(Set<String> selected, boolean freeze, boolean stamp) {
    CacheAssembly cache = options.cache();
    GateRun run = GateRun.of(spec, options.root(), selected, cache, options.since());
    if (stamp) {
      new StampsFile(options.root()).write(new Stamps().of(run.tree()).keySet());
    }
    if (freeze) {
      new BaselineFile(options.root())
          .write(
              run.kept().stream()
                  .filter(finding -> !finding.advisory())
                  .map(Finding::frozen)
                  .toList());
      cache.finish();
      return 0;
    }
    List<Finding> reported = run.reported(spec);
    print(reported);
    cache.finish();
    return exit(reported);
  }

  void print(List<Finding> reported) {
    switch (options.format()) {
      case JSON -> spec.commandLine().getOut().printf("%s", new FindingsJson().write(reported));
      case SARIF ->
          spec.commandLine()
              .getOut()
              .printf(
                  "%s",
                  new FindingsSarif(new ManifestVersion().getVersion()[0], Gates.descriptions())
                      .write(reported));
      case HUMAN ->
          reported.forEach(finding -> spec.commandLine().getOut().println(finding.printed()));
    }
  }

  static int exit(List<Finding> reported) {
    return reported.stream().allMatch(Finding::advisory) ? 0 : 1;
  }
}
