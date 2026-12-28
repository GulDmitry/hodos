package dev.hodos.check;

import dev.hodos.core.digest.Sha256;
import dev.hodos.core.port.Cache;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Turn;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

public final class KeptVerdicts implements Model {

  private final Model model;
  private final Cache cache;
  private final String name;

  public KeptVerdicts(Model model, Cache cache, String name) {
    this.model = model;
    this.cache = cache;
    this.name = name;
  }

  @Override
  public Turn next(Conversation conversation, Duration within) {
    String key = "meaning\t" + Sha256.of(name + "\n" + conversation);
    Optional<String> kept = cache.read(key);
    if (kept.isPresent()) {
      return new Turn(kept.get(), List.of(), 0, 0);
    }
    Turn turn = model.next(conversation, within);
    cache.write(key, turn.text());
    return turn;
  }
}
