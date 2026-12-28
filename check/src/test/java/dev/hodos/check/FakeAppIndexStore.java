package dev.hodos.check;

import dev.hodos.core.appindex.AppIndex;
import dev.hodos.core.port.AppIndexStore;
import java.util.Optional;

record FakeAppIndexStore(Optional<AppIndex> stored) implements AppIndexStore {

  @Override
  public Optional<AppIndex> read() {
    return stored;
  }

  @Override
  public void write(AppIndex index) {
    throw new UnsupportedOperationException("a gate writes no app index");
  }
}
