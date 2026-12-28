package dev.hodos.check;

import dev.hodos.core.finding.Stamp;
import dev.hodos.core.port.StampStore;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

record FakeStampStore(Optional<List<Stamp>> read) implements StampStore {

  @Override
  public void write(Collection<Stamp> stamps) {
    throw new UnsupportedOperationException("a gate never writes stamps");
  }
}
