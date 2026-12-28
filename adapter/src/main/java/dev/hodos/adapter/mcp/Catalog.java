package dev.hodos.adapter.mcp;

import dev.hodos.core.index.Parameter;
import dev.hodos.core.index.Steering;
import dev.hodos.core.index.Verb;
import dev.hodos.core.page.Answer;
import dev.hodos.core.port.Judging;
import dev.hodos.core.port.Tasking;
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
  private final OptIns optIns;

  Catalog(Asking asking, Surface surface, OptIns optIns) {
    this.asking = asking;
    this.surface = surface;
    this.optIns = optIns;
  }

  List<Definition> definitions() {
    return Stream.of(
            Arrays.stream(Verb.values()).map(verb -> Definition.of(verb, surface)),
            optIns.tasking().stream()
                .flatMap(_ -> Stream.of(Definition.tasks(), Definition.task())),
            optIns.judging().stream().map(_ -> Definition.checking()))
        .flatMap(each -> each)
        .toList();
  }

  Optional<Answer> call(String name, Map<String, Object> arguments) {
    Optional<Judging> judging = optIns.judging();
    if (judging.isPresent() && Definition.CHECK.equals(name)) {
      return Optional.of(judged(judging.get(), text(arguments.get(Definition.SCOPE))));
    }
    Optional<Tasking> tasking = optIns.tasking();
    if (tasking.isPresent() && Definition.TASKS.equals(name)) {
      return Optional.of(
          new Steering()
              .steered(
                  Definition.TASKS,
                  "The app index holds no task lines. Call `search` with the task's words.",
                  "`task` with the ids of the lines read",
                  tasking
                      .get()
                      .tasks(
                          Optional.of(text(arguments.get(Definition.CONTINUE)))
                              .filter(id -> !id.isEmpty()))));
    }
    if (tasking.isPresent() && Definition.TASK.equals(name)) {
      List<String> ids = ids(arguments.get(Definition.ID));
      return Optional.of(
          ids.size() > Definition.MOST_CARDS
              ? Answer.refused(
                  "`task` takes at most " + Definition.MOST_CARDS + " of `id`, not " + ids.size())
              : new Steering()
                  .steered(
                      Definition.TASK,
                      "The cards are empty. Call `tasks` to list the card ids.",
                      "`task` with fewer ids",
                      tasking
                          .get()
                          .task(
                              ids,
                              Optional.of(text(arguments.get(Definition.CONTINUE)))
                                  .filter(id -> !id.isEmpty()))));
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
                Optional.of(text(arguments.get(Definition.CONTINUE))).filter(id -> !id.isEmpty()),
                pageTokens(arguments.get(Definition.PAGE_TOKENS))));
  }

  private static Optional<Integer> pageTokens(@Nullable Object value) {
    return value instanceof Number number && number.intValue() >= 1
        ? Optional.of(number.intValue())
        : Optional.empty();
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

  private static List<String> ids(@Nullable Object value) {
    return value instanceof List<?> values
        ? values.stream().map(Catalog::text).toList()
        : List.of(text(value));
  }

  private static String text(@Nullable Object value) {
    return value == null ? "" : String.valueOf(value);
  }
}
