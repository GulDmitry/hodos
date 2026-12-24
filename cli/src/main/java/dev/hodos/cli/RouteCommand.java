package dev.hodos.cli;

import dev.hodos.core.index.Verb;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Parameters;

@Command(name = "route", mixinStandardHelpOptions = true)
final class RouteCommand implements Callable<Integer> {

  @Parameters(index = "0", arity = "0..1", paramLabel = "<task>", description = "The task.")
  private String task = "";

  @Mixin private final VerbOptions options = new VerbOptions();

  @Override
  public Integer call() {
    options.answer(Verb.ROUTE, List.of(task));
    return 0;
  }
}
