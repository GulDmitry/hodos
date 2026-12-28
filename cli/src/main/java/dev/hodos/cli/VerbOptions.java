package dev.hodos.cli;

import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.CacheOptions;
import dev.hodos.core.index.Verb;
import dev.hodos.core.page.Answer;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Spec;

final class VerbOptions {

  @Option(names = "--tree", paramLabel = "<directory>", description = "The tree; default `.`.")
  private Path root = Path.of(".");

  @Option(names = "--continue", paramLabel = "<id>", description = "The rest of an answer.")
  private Optional<String> continued = Optional.empty();

  @Option(
      names = "--page-tokens",
      paramLabel = "<n>",
      description = "The size of the page in tokens; default the verb's cap, no maximum.")
  private Optional<Integer> pageTokens = Optional.empty();

  @Mixin private final CacheOptions cache = new CacheOptions();

  @Spec(Spec.Target.MIXEE)
  private CommandSpec spec;

  Path root() {
    return root;
  }

  void answer(Verb verb, List<String> given) {
    if (pageTokens.filter(tokens -> tokens < 1).isPresent()) {
      throw new ParameterException(
          spec.commandLine(), "`--page-tokens` is " + pageTokens.get() + ", not 1 or more");
    }
    CacheAssembly opened = CacheAssembly.of(root, HodosCommand.locationsOf(spec), cache);
    Answer answer =
        new Indexing(spec)
            .index(root, false, opened)
            .verbs()
            .answer(verb, given, continued, pageTokens);
    opened.finish();
    answer
        .refusal()
        .ifPresent(refused -> {
          throw new ParameterException(spec.commandLine(), refused);
        });
    spec.commandLine().getOut().printf("%s", answer.text());
  }
}
