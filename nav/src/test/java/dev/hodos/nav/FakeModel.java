package dev.hodos.nav;

import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Turn;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

final class FakeModel implements Model {

  private final Iterator<Turn> turns;
  private final List<Conversation> asked = new ArrayList<>();
  private final List<Duration> given = new ArrayList<>();

  FakeModel(List<Turn> turns) {
    this.turns = List.copyOf(turns).iterator();
  }

  @Override
  public Turn next(Conversation conversation, Duration within) {
    asked.add(conversation);
    given.add(within);
    return turns.next();
  }

  List<Conversation> asked() {
    return List.copyOf(asked);
  }

  List<Duration> given() {
    return List.copyOf(given);
  }
}
