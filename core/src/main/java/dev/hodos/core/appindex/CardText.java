package dev.hodos.core.appindex;

import dev.hodos.core.index.Capped;
import dev.hodos.core.index.Continuation;
import java.util.List;
import java.util.stream.IntStream;

public final class CardText {

  private static final String VERB = "task";

  private final int cap;

  public CardText(int cap) {
    this.cap = cap;
  }

  public static String render(Card card) {
    StringBuilder text = new StringBuilder();
    text.append("# ").append(card.title()).append("\nid: ").append(card.id()).append('\n');
    if (!card.preconditions().isEmpty()) {
      text.append("\nPreconditions:\n");
      card.preconditions().forEach(given -> text.append("- ").append(given).append('\n'));
    }
    text.append("\nSteps:\n");
    List<Step> steps = card.steps();
    IntStream.range(0, steps.size()).forEach(at -> step(text, at + 1, steps.get(at)));
    steps.stream()
        .map(Step::then)
        .filter(then -> !then.isBlank())
        .reduce((first, second) -> second)
        .ifPresent(then -> text.append("\nExpected: ").append(then).append('\n'));
    if (!card.states().isEmpty()) {
      text.append("\nStates: ").append(String.join(", ", card.states())).append('\n');
    }
    return text.toString();
  }

  public String part(Card card, int offset) {
    return new Capped(cap)
        .part(
            render(card),
            new Continuation(
                VERB, List.of(card.id()), offset, card.fingerprint().substring(0, 12)));
  }

  private static void step(StringBuilder text, int number, Step step) {
    text.append(number)
        .append(". ")
        .append(step.target())
        .append(" · ")
        .append(step.effect().label());
    if (step.binding() == Binding.ROUTE) {
      text.append(" · expect ").append(local(step.node()));
    }
    if (step.effect().confirmed()) {
      text.append(" · confirm: human");
    }
    text.append('\n');
    step.route()
        .ifPresent(route ->
            text.append("   fallback: ")
                .append(route)
                .append(step.screen().map(screen -> " (" + local(screen) + ")").orElse(""))
                .append('\n'));
    if (!step.when().isBlank()) {
      text.append("   WHEN ").append(step.when()).append('\n');
    }
    if (!step.then().isBlank()) {
      text.append("   THEN ").append(step.then()).append('\n');
    }
  }

  private static String local(String id) {
    return id.substring(id.indexOf(':') + 1);
  }
}
