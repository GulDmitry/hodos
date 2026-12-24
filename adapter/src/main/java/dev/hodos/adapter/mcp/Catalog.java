package dev.hodos.adapter.mcp;

import dev.hodos.core.index.Answer;
import dev.hodos.core.index.Parameter;
import dev.hodos.core.index.Steering;
import dev.hodos.core.index.Verb;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

final class Catalog {

  private final Asking asking;
  private final Surface surface;
  private final Optional<Judging> judging;

  Catalog(Asking asking, Surface surface, Optional<Judging> judging) {
    this.asking = asking;
    this.surface = surface;
    this.judging = judging;
  }

  List<Definition> definitions() {
    return Stream.concat(
            Arrays.stream(Verb.values()).map(verb -> Definition.of(verb, surface)),
            judging.stream().map(_ -> Definition.checking()))
        .toList();
  }

  Optional<Answer> call(String name, Map<String, Object> arguments) {
    if (judging.isPresent() && Definition.CHECK.equals(name)) {
      return Optional.of(judged(judging.get(), text(arguments.get(Definition.SCOPE))));
    }
    return Arrays.stream(Verb.values())
        .filter(verb -> verb.label().equals(name))
        .findFirst()
        .map(verb -> answered(verb, arguments));
  }

  private Answer answered(Verb verb, Map<String, Object> arguments) {
    List<String> given = new ArrayList<>();
    for (Parameter parameter : verb.schema()) {
      Object value = arguments.get(parameter.name());
      if (parameter.many() && value instanceof List<?> values) {
        values.forEach(each -> given.add(text(each)));
      } else {
        given.add(text(value));
      }
    }
    return new Steering()
        .steered(
            verb,
            asking.answer(
                verb,
                given,
                Optional.of(text(arguments.get(Definition.CONTINUE))).filter(id -> !id.isEmpty())));
  }

  private static Answer judged(Judging judging, String scope) {
    if (leaves(scope)) {
      return Answer.refused("`" + scope + "` leaves the tree");
    }
    Answer answer = judging.judged(scope);
    return answer.refusal().isEmpty() && answer.text().isEmpty()
        ? Answer.of("No finding.\n")
        : answer;
  }

  private static boolean leaves(String scope) {
    try {
      Path path = Path.of(scope);
      return path.isAbsolute() || path.normalize().startsWith("..");
    } catch (InvalidPathException _) {
      return false;
    }
  }

  private static String text(@Nullable Object value) {
    return value == null ? "" : String.valueOf(value);
  }
}
