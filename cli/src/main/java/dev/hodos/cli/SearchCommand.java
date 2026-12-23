package dev.hodos.cli;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.UnknownKindException;
import dev.hodos.core.index.Search;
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
    name = "search",
    description = "Ranks the tree's nodes by BM25 over the query's words, one line per node.",
    mixinStandardHelpOptions = true)
final class SearchCommand implements Callable<Integer> {

  @Parameters(index = "0", arity = "0..1", paramLabel = "<query>", description = "The words.")
  private String query = "";

  @Option(names = "--kind", paramLabel = "<kind>", description = "Only nodes of this kind.")
  private String kind = "";

  @Option(names = "--tree", paramLabel = "<directory>", description = "The tree; default `.`.")
  private Path root = Path.of(".");

  @Option(names = "--continue", paramLabel = "<id>", description = "The rest of an answer.")
  private Optional<String> continued = Optional.empty();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    new Answering(spec, "search")
        .answer(
            root,
            List.of(query, kind),
            continued,
            indexed -> indexed.configuration().caps().searchTokens(),
            (indexed, asked) ->
                new Search(indexed.index()).answer(asked.get(0), kind(asked.get(1))));
    return 0;
  }

  private Optional<NodeKind> kind(String named) {
    try {
      return named.isEmpty() ? Optional.empty() : Optional.of(NodeKind.named(named, "--kind"));
    } catch (UnknownKindException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }
}
