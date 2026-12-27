package dev.hodos.cli;

import dev.hodos.adapter.nav.CaseReader;
import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.index.Shortlist;
import dev.hodos.core.nav.CaseException;
import dev.hodos.nav.Ceiling;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "ceiling",
    description =
        "Prints how many cases hold all their gold in the top k requirements of the shortlist's"
            + " ranking; no model is called.",
    mixinStandardHelpOptions = true)
final class NavCeilingCommand implements Callable<Integer> {

  @Parameters(index = "0", paramLabel = "<cases>", description = "The directory of the cases.")
  private Path cases;

  @Option(names = "--tree", paramLabel = "<directory>", description = "The tree; default `.`.")
  private Path root = Path.of(".");

  @Option(
      names = "--k",
      split = ",",
      defaultValue = "5,10,20,40",
      paramLabel = "<sizes>",
      description = "The list sizes to try. Default: ${DEFAULT-VALUE}.")
  private List<Integer> sizes = List.of();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    Indexing.Indexed indexed = new Indexing(spec).index(root, false);
    Shortlist shortlist =
        new Shortlist(
            indexed.index(), new FlatIndex(indexed.configuration().caps().flatIndexTokens()));
    try {
      spec.commandLine()
          .getOut()
          .printf(
              "%s", new Ceiling(shortlist::rankedIds).text(new CaseReader().read(cases), sizes));
    } catch (CaseException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
    return 0;
  }
}
