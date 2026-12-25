package dev.hodos.loop.launch;

import dev.hodos.loop.seam.Room;
import dev.hodos.loop.verb.Context;
import java.util.Optional;

public final class LaunchRoom implements Room {

  private final Context context;

  public LaunchRoom(Context context) {
    this.context = context;
  }

  @Override
  public Optional<String> refusal(int running) {
    context.terminal().notBuilt("launch room");
    return Optional.empty();
  }
}
