package dev.hodos.core.nav;

import dev.hodos.core.digest.Sha256;
import dev.hodos.core.port.Answers;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Turn;
import java.time.Duration;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A model that asks the one it wraps only what its answers do not hold. The key is the model's name
 * and the whole conversation: system text, messages and tools. A kept turn comes back with the
 * tokens it was made with, so a rerun reports the figures of the run that made the answer.
 */
public final class KeptModel implements Model {

  private final Model model;
  private final Answers answers;
  private final String name;
  private final AtomicInteger made = new AtomicInteger();
  private final AtomicInteger kept = new AtomicInteger();
  private final Set<Turn> fromAnswers =
      Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

  public KeptModel(Model model, Answers answers, String name) {
    this.model = model;
    this.answers = answers;
    this.name = name;
  }

  @Override
  public Turn next(Conversation conversation, Duration within) {
    String key = "answer\t" + Sha256.of(name + "\n" + conversation);
    Optional<Turn> held = answers.read(key);
    if (held.isPresent()) {
      kept.incrementAndGet();
      fromAnswers.add(held.get());
      return held.get();
    }
    Turn turn = model.next(conversation, within);
    made.incrementAndGet();
    answers.write(key, turn);
    return turn;
  }

  public int made() {
    return made.get();
  }

  public int kept() {
    return kept.get();
  }

  public boolean wasKept(Turn turn) {
    return fromAnswers.remove(turn);
  }
}
