package dev.hodos.nav;

import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.KeptModel;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Turn;
import java.time.Duration;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class Spend implements Model {

  private final Model model;
  private final Spending spending;
  private final AtomicReference<OptionalDouble> spent =
      new AtomicReference<>(OptionalDouble.empty());
  private final AtomicInteger made = new AtomicInteger();
  private final AtomicReference<Optional<String>> past = new AtomicReference<>(Optional.empty());

  public Spend(Model model, Spending spending) {
    this.model = model;
    this.spending = spending;
  }

  @Override
  public Turn next(Conversation conversation, Duration within) {
    Optional<String> ended = past();
    if (ended.isPresent()) {
      throw new SpendException(ended.get());
    }
    Turn turn = model.next(conversation, within);
    made.incrementAndGet();
    if (model instanceof KeptModel held && held.wasKept(turn)) {
      return turn;
    }
    OptionalDouble call =
        spending.cost(
            turn.usage().inputTokens(),
            turn.usage().outputTokens(),
            turn.usage().cacheWritten(),
            turn.usage().cacheRead());
    if (call.isEmpty()) {
      return turn;
    }
    double run = count(call.getAsDouble());
    passed("the call has cost", call.getAsDouble(), spending.callCeiling(), "call");
    passed("the run has cost", run, spending.runCeiling(), "run");
    return turn;
  }

  public Calls calls() {
    return model instanceof KeptModel held
        ? new Calls(held.made(), held.kept())
        : new Calls(made.get(), 0);
  }

  public Spending spending() {
    return spending;
  }

  public OptionalDouble spent() {
    return spent.get();
  }

  public Optional<String> past() {
    return past.get();
  }

  private double count(double call) {
    return spent.updateAndGet(sum -> OptionalDouble.of(sum.orElse(0) + call)).getAsDouble();
  }

  private void passed(String what, double cost, OptionalDouble ceiling, String key) {
    if (ceiling.isPresent() && cost > ceiling.getAsDouble()) {
      String message =
          String.format(
              Locale.ROOT,
              "%s %.4f, past the key `nav.ceiling.%s` of %.4f",
              what,
              cost,
              key,
              ceiling.getAsDouble());
      past.updateAndGet(first -> first.or(() -> Optional.of(message)));
      throw new SpendException(message);
    }
  }
}
