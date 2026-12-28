package dev.hodos.cli;

import dev.hodos.core.index.Verb;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(
    name = "search",
    mixinStandardHelpOptions = true,
    footerHeading = "%nExample:%n",
    footer = "  hodos search \"continuation id\" --kind requirement")
final class SearchCommand implements Callable<Integer> {

  @Parameters(index = "0", arity = "0..1", paramLabel = "<query>", description = "The words.")
  private String query = "";

  @Option(names = "--kind", paramLabel = "<kind>", description = "Only nodes of this kind.")
  private String kind = "";

  @Mixin private final VerbOptions options = new VerbOptions();

  @Override
  public Integer call() {
    options.answer(Verb.SEARCH, List.of(query, kind));
    return 0;
  }
}
