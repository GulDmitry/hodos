package dev.hodos.core.cache;

import dev.hodos.core.port.Cache;
import java.util.Optional;

public final class NoCache implements Cache {

  @Override
  public Optional<String> read(String key) {
    return Optional.empty();
  }

  @Override
  public void write(String key, String payload) {}

  @Override
  public void finish() {}
}
