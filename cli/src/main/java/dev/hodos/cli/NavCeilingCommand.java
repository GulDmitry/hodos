package dev.hodos.cli;

import dev.hodos.adapter.nav.CaseReader;
import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.nav.Ceiling;
import dev.hodos.nav.Rankings;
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

  @Option(
      names = "--arms",
      split = ",",
      paramLabel = "<arms>",
      description =
          "The arms to rank by: flat, search, neighbours; default: flat alone, with no arm line.")
  private List<String> arms = List.of();

  @Option(
      names = "--format",
      defaultValue = "text",
      paramLabel = "<format>",
      description = "text or tsv, one row a case and arm. Default: ${DEFAULT-VALUE}.")
  private String format = "text";

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    List<Arm> named = arms.isEmpty() ? List.of(Arm.FLAT) : new RankedArms(spec).of(arms);
    boolean tsv = "tsv".equals(format);
    if (!tsv && !"text".equals(format)) {
      throw new ParameterException(spec.commandLine(), "Unknown format: " + format);
    }
    Indexing.Indexed indexed = new Indexing(spec).index(root, false);
    Rankings rankings =
        new Rankings(
            indexed.index(), new FlatIndex(indexed.configuration().caps().flatIndexTokens()));
    try {
      print(rankings, named, tsv, new CaseReader().read(cases));
    } catch (CaseException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
    return 0;
  }

  private void print(Rankings rankings, List<Arm> named, boolean tsv, List<Case> read) {
    if (tsv) {
      spec.commandLine().getOut().print(Ceiling.header(sizes));
    }
    for (Arm each : named) {
      Ceiling ceiling = new Ceiling(rankings.of(each));
      if (tsv) {
        spec.commandLine()
            .getOut()
            .print(
                ceiling.rows(
                    each.label(),
                    String.valueOf(root.toAbsolutePath().normalize().getFileName()),
                    read,
                    sizes));
      } else {
        if (!arms.isEmpty()) {
          spec.commandLine().getOut().printf("arm %s%n", each.label());
        }
        spec.commandLine().getOut().print(ceiling.text(read, sizes));
      }
    }
    spec.commandLine().getOut().flush();
  }
}
