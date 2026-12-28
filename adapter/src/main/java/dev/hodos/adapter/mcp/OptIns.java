package dev.hodos.adapter.mcp;

import dev.hodos.core.port.Judging;
import dev.hodos.core.port.Tasking;
import java.util.Optional;

public record OptIns(Optional<Judging> judging, Optional<Tasking> tasking) {

  public static OptIns none() {
    return new OptIns(Optional.empty(), Optional.empty());
  }

  public static OptIns checking(Judging judging) {
    return new OptIns(Optional.of(judging), Optional.empty());
  }
}
