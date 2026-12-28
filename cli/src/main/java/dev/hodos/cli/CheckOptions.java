package dev.hodos.cli;

import dev.hodos.adapter.json.BaselineFile;
import dev.hodos.adapter.json.PrecisionFile;
import dev.hodos.adapter.json.StampsFile;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.CacheOptions;
import dev.hodos.cli.compose.GateRun;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command
final class CheckOptions {

  @Parameters(
      index = "0",
      arity = "0..1",
      defaultValue = ".",
      paramLabel = "<directory>",
      description = "The tree to read; the working directory when left out.")
  private Path root = Path.of(".");

  @Option(
      names = "--format",
      defaultValue = "human",
      paramLabel = "<format>",
      description =
          "human: one finding per line; json: one JSON document; sarif: one SARIF 2.1.0 log, for"
              + " a command reporting findings. Default: ${DEFAULT-VALUE}.")
  private ReportFormat format = ReportFormat.HUMAN;

  @Option(
      names = "--since",
      paramLabel = "<revision>",
      description =
          "The git revision the gates needing two revisions compare the tree with, such as"
              + " `drift`; none by default.")
  private @Nullable String since;

  @Mixin private final CacheOptions cache = new CacheOptions();

  Path root() {
    return root;
  }

  CacheAssembly cache() {
    return CacheAssembly.of(root, cache);
  }

  CacheAssembly cache(CommandSpec spec) {
    return CacheAssembly.of(root, HodosCommand.locationsOf(spec), cache);
  }

  Optional<String> since() {
    return Optional.ofNullable(since);
  }

  GateRun run(CommandSpec spec, Set<String> selected, CacheAssembly opened) {
    return GateRun.of(
        spec,
        HodosCommand.root(spec).hosting(),
        root,
        selected,
        opened,
        since(),
        HodosCommand.locationsOf(spec));
  }

  StampsFile stamps() {
    return new StampsFile(root);
  }

  BaselineFile baseline() {
    return new BaselineFile(root);
  }

  PrecisionFile precision() {
    return new PrecisionFile(root);
  }

  ReportFormat format() {
    return format;
  }
}
