package dev.hodos.cli;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.UnknownKindException;
import dev.hodos.core.index.Lookup;
import dev.hodos.core.index.Neighbours;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "neighbours",
    description = "Lists the nodes one edge away: edge kind, direction and id, by kind then id.",
    mixinStandardHelpOptions = true)
final class NeighboursCommand implements Callable<Integer> {

  @Parameters(index = "0", arity = "0..1", paramLabel = "<id>", description = "A canonical id.")
  private String id = "";

  @Option(names = "--edge", paramLabel = "<kind>", description = "Only edges of this kind.")
  private String edge = "";

  @Option(names = "--tree", paramLabel = "<directory>", description = "The tree; default `.`.")
  private Path root = Path.of(".");

  @Option(names = "--continue", paramLabel = "<id>", description = "The rest of an answer.")
  private Optional<String> continued = Optional.empty();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    new Answering(spec, "neighbours")
        .answer(
            root,
            List.of(id, edge),
            continued,
            indexed -> indexed.configuration().caps().neighboursTokens(),
            (indexed, asked) -> {
              Lookup lookup = new Lookup(indexed.index());
              if (lookup.node(asked.get(0)).isEmpty()) {
                throw new ParameterException(spec.commandLine(), lookup.unknown(asked.get(0)));
              }
              return new Neighbours(indexed.index()).answer(asked.get(0), kind(asked.get(1)));
            });
    return 0;
  }

  private Optional<EdgeKind> kind(String named) {
    try {
      return named.isEmpty() ? Optional.empty() : Optional.of(EdgeKind.named(named, "--edge"));
    } catch (UnknownKindException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }
}
