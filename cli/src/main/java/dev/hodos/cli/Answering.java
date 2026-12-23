package dev.hodos.cli;

import dev.hodos.core.index.Capped;
import dev.hodos.core.index.Continuation;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.ToIntFunction;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

final class Answering {

  private final CommandSpec spec;
  private final String verb;

  Answering(CommandSpec spec, String verb) {
    this.spec = spec;
    this.verb = verb;
  }

  void answer(
      Path root,
      List<String> given,
      Optional<String> continued,
      ToIntFunction<Indexing.Indexed> cap,
      BiFunction<Indexing.Indexed, List<String>, String> answer) {
    if (continued.isEmpty() && given.getFirst().isEmpty()) {
      throw new ParameterException(
          spec.commandLine(), "`hodos " + verb + "` needs its first argument or --continue");
    }
    Indexing.Indexed indexed = new Indexing(spec).index(root, false);
    String hash = indexed.index().meta().hash();
    Continuation asked =
        continued
            .map(id ->
                Continuation.of(id)
                    .orElseThrow(() ->
                        new ParameterException(
                            spec.commandLine(), "`" + id + "` is no continuation id")))
            .orElseGet(() -> new Continuation(verb, given, 0, hash));
    asked
        .refused(verb, given.size(), hash)
        .ifPresent(refused -> {
          throw new ParameterException(spec.commandLine(), refused);
        });
    String whole = answer.apply(indexed, asked.arguments());
    spec.commandLine()
        .getOut()
        .printf("%s", new Capped(cap.applyAsInt(indexed)).part(whole, asked));
  }
}
