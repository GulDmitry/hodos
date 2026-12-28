package dev.hodos.cli;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

@Command(
    name = "check",
    description = "Runs every deterministic gate over a tree of specifications, or the one named.",
    mixinStandardHelpOptions = true,
    subcommands = CheckMeaningCommand.class)
final class CheckCommand implements Callable<Integer> {

  @Mixin private final CheckOptions options = new CheckOptions();

  @Option(
      names = "--freeze",
      description = "Writes every finding to hodos-baseline.json, so only a new one is reported.")
  private boolean freeze;

  @Option(
      names = "--stamp",
      description =
          "Writes each reviewed link with its specification end's fingerprint to"
              + " hodos-stamps.json, so the gate `stamps` reports one changed since.")
  private boolean stamp;

  @Option(
      names = "--labels",
      paramLabel = "<file>",
      description =
          "A tab-separated file of `path`, `line` and `label` (`right` or `wrong`) naming the"
              + " findings that are right; prints `precision: <right> of <labelled>, <n>"
              + " unlabelled` after the findings.")
  private @Nullable Path labels;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    return new CheckRun(spec, options).run(Set.of(), freeze, stamp, labels);
  }
}
