package dev.hodos.cli;

import dev.hodos.core.index.Lookup;
import dev.hodos.core.index.Open;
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
    name = "open",
    description = "Prints one node's own source text as written: a requirement with its scenarios.",
    mixinStandardHelpOptions = true)
final class OpenCommand implements Callable<Integer> {

  @Parameters(index = "0", arity = "0..1", paramLabel = "<id>", description = "A canonical id.")
  private String id = "";

  @Option(names = "--tree", paramLabel = "<directory>", description = "The tree; default `.`.")
  private Path root = Path.of(".");

  @Option(names = "--continue", paramLabel = "<id>", description = "The rest of an answer.")
  private Optional<String> continued = Optional.empty();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    new Answering(spec, "open")
        .answer(
            root,
            List.of(id),
            continued,
            indexed -> indexed.configuration().caps().openTokens(),
            (indexed, asked) -> {
              Lookup lookup = new Lookup(indexed.index());
              return lookup
                  .node(asked.get(0))
                  .map(new Open(indexed.tree())::answer)
                  .orElseThrow(() ->
                      new ParameterException(spec.commandLine(), lookup.unknown(asked.get(0))));
            });
    return 0;
  }
}
