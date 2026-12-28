package dev.hodos.adapter.java;

import dev.hodos.core.port.Cache;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class FakeCache implements Cache {

  private final Map<String, String> entries = new LinkedHashMap<>();

  @Override
  public Optional<String> read(String key) {
    return Optional.ofNullable(entries.get(key));
  }

  @Override
  public void write(String key, String payload) {
    entries.put(key, payload);
  }

  @Override
  public void finish() {}

  public List<String> keys() {
    return List.copyOf(entries.keySet());
  }
}
