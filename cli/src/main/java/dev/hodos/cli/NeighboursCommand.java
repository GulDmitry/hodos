package dev.hodos.cli;

import dev.hodos.core.index.Verb;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(name = "neighbours", mixinStandardHelpOptions = true)
final class NeighboursCommand implements Callable<Integer> {

  @Parameters(index = "0", arity = "0..1", paramLabel = "<id>", description = "A canonical id.")
  private String id = "";

  @Option(names = "--edge", paramLabel = "<kind>", description = "Only edges of this kind.")
  private String edge = "";

  @Mixin private final VerbOptions options = new VerbOptions();

  @Override
  public Integer call() {
    options.answer(Verb.NEIGHBOURS, List.of(id, edge));
    return 0;
  }
}
