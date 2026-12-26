package dev.hodos.check;

import dev.hodos.core.appindex.AppIndex;
import dev.hodos.core.appindex.UnreadableAppIndex;
import dev.hodos.core.port.AppIndexStore;
import java.util.Optional;

record FakeUnreadableAppIndexStore() implements AppIndexStore {

  @Override
  public Optional<AppIndex> read() {
    throw new UnreadableAppIndex("not JSON", new IllegalArgumentException("not JSON"));
  }

  @Override
  public void write(AppIndex index) {
    throw new UnsupportedOperationException("a gate writes no app index");
  }
}
