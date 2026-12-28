package dev.hodos.cli;

import dev.hodos.adapter.json.FindingsJson;
import dev.hodos.adapter.json.LabelFile;
import dev.hodos.adapter.sarif.FindingsSarif;
import dev.hodos.check.Exemptions;
import dev.hodos.check.Labelled;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.GateRun;
import dev.hodos.cli.compose.Gates;
import dev.hodos.core.change.Stamps;
import dev.hodos.core.finding.Finding;
import java.nio.file.Path;
import java.util.List;
import java.util.SequencedMap;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Help.Ansi.Style;
import picocli.CommandLine.Help.ColorScheme;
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
    return run(selected, freeze, stamp, null);
  }

  int run(Set<String> selected, boolean freeze, boolean stamp, @Nullable Path labels) {
    CacheAssembly cache = options.cache(spec);
    GateRun run = options.run(spec, selected, cache);
    if (stamp) {
      Exemptions exemptions = new Exemptions(run.configuration().exempt());
      options
          .stamps()
          .write(new Stamps(path -> exemptions.exempt("stamps", path)).of(run.tree()).keySet());
    }
    if (freeze) {
      options
          .baseline()
          .write(
              run.kept().stream()
                  .filter(finding -> !finding.advisory())
                  .map(Finding::frozen)
                  .toList());
      cache.finish();
      return 0;
    }
    List<Finding> reported = run.reported(spec);
    print(reported, Gates.descriptions(run.gates()));
    if (labels != null) {
      Labelled precision =
          Labelled.of(
              reported.stream().filter(finding -> "hidden".equals(finding.gate())).toList(),
              new LabelFile(labels).read());
      (options.format() == ReportFormat.HUMAN
              ? spec.commandLine().getOut()
              : spec.commandLine().getErr())
          .println(precision.printed());
    }
    cache.finish();
    return exit(reported);
  }

  void print(List<Finding> reported) {
    print(reported, Gates.descriptions());
  }

  private void print(List<Finding> reported, SequencedMap<String, String> rules) {
    switch (options.format()) {
      case JSON -> spec.commandLine().getOut().printf("%s", new FindingsJson().write(reported));
      case SARIF ->
          spec.commandLine()
              .getOut()
              .printf(
                  "%s",
                  new FindingsSarif(new ManifestVersion().getVersion()[0], rules).write(reported));
      case HUMAN -> {
        ColorScheme scheme = spec.commandLine().getColorScheme();
        reported.forEach(finding -> spec.commandLine().getOut().println(styled(scheme, finding)));
      }
    }
  }

  private static String styled(ColorScheme scheme, Finding finding) {
    String location = finding.path() + ":" + finding.line();
    String gate = finding.printed().substring(finding.reference().length() + 1);
    return scheme.apply(location, List.of(Style.bold))
        + finding.reference().substring(location.length())
        + " "
        + scheme.apply(gate, List.of(Style.faint));
  }

  static int exit(List<Finding> reported) {
    return reported.stream().allMatch(Finding::advisory) ? 0 : 1;
  }
}
