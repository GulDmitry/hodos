package dev.hodos.cli;

import dev.hodos.adapter.json.ReviewJson;
import dev.hodos.advise.Reviews;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.GateRun;
import dev.hodos.core.advise.Review;
import dev.hodos.core.finding.Finding;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

@Command(
    name = "review",
    description =
        "Runs every gate and advise: each finding with the advice that clears it beside it.",
    mixinStandardHelpOptions = true)
final class ReviewCommand implements Callable<Integer> {

  @Mixin private final CheckOptions options = new CheckOptions();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    ReportFormat chosen = options.format().withoutFindings(spec.commandLine());
    CacheAssembly cache = options.cache();
    GateRun run =
        GateRun.of(spec, HodosCommand.root(spec).hosting(), options.root(), Set.of(), cache);
    List<Finding> reported = run.reported(spec);
    Review review = Reviews.of(reported, run.advice());
    spec.commandLine()
        .getOut()
        .printf(
            "%s",
            chosen == ReportFormat.JSON ? new ReviewJson().write(review) : Reviews.text(review));
    cache.finish();
    return CheckRun.exit(reported);
  }
}
