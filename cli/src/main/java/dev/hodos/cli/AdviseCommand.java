package dev.hodos.cli;

import dev.hodos.adapter.json.AdviceJson;
import dev.hodos.advise.Advice;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.GateRun;
import dev.hodos.core.advise.Recommendation;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

@Command(
    name = "advise",
    description =
        "Prints the restructurings that would clear the most findings of a tree; edits nothing.",
    mixinStandardHelpOptions = true)
final class AdviseCommand implements Callable<Integer> {

  @Mixin private final CheckOptions options = new CheckOptions();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    ReportFormat chosen = options.format().withoutFindings(spec.commandLine());
    CacheAssembly cache = options.cache();
    List<Recommendation> recommendations =
        GateRun.of(spec, HodosCommand.root(spec).hosting(), options.root(), Set.of(), cache)
            .advice();
    spec.commandLine()
        .getOut()
        .printf(
            "%s",
            chosen == ReportFormat.JSON
                ? new AdviceJson().write(recommendations)
                : Advice.text(recommendations));
    cache.finish();
    return 0;
  }
}
