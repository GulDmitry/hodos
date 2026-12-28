package dev.hodos.core.nav;

import dev.hodos.core.port.Answers;
import dev.hodos.core.port.Turn;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class FakeAnswers implements Answers {

  private final Map<String, Turn> held = new HashMap<>();

  @Override
  public Optional<Turn> read(String key) {
    return Optional.ofNullable(held.get(key));
  }

  @Override
  public void write(String key, Turn turn) {
    held.put(key, turn);
  }
}
