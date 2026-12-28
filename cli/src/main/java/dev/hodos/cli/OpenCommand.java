package dev.hodos.cli;

import dev.hodos.core.index.Verb;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Parameters;

@Command(
    name = "open",
    mixinStandardHelpOptions = true,
    footerHeading = "%nExample:%n",
    footer = "  hodos open 'index#requirement:open-returns-one-to-five-nodes-verbatim'")
final class OpenCommand implements Callable<Integer> {

  @Parameters(
      arity = "0..*",
      paramLabel = "<id>",
      description = "One to five canonical ids, answered in the order given.")
  private List<String> ids = new ArrayList<>();

  @Mixin private final VerbOptions options = new VerbOptions();

  @Override
  public Integer call() {
    options.answer(Verb.OPEN, List.copyOf(ids));
    return 0;
  }
}
