package dev.hodos.check;

import dev.hodos.core.port.Cache;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class FakeMapCache implements Cache {

  private final Map<String, String> kept = new HashMap<>();

  @Override
  public Optional<String> read(String key) {
    return Optional.ofNullable(kept.get(key));
  }

  @Override
  public void write(String key, String payload) {
    kept.put(key, payload);
  }

  @Override
  public void finish() {}
}
