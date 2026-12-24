package dev.hodos.cli;

import dev.hodos.core.index.Verb;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Parameters;

@Command(name = "open", mixinStandardHelpOptions = true)
final class OpenCommand implements Callable<Integer> {

  @Parameters(index = "0", arity = "0..1", paramLabel = "<id>", description = "A canonical id.")
  private String id = "";

  @Mixin private final VerbOptions options = new VerbOptions();

  @Override
  public Integer call() {
    options.answer(Verb.OPEN, List.of(id));
    return 0;
  }
}
