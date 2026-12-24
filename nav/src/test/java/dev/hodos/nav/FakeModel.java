package dev.hodos.nav;

import dev.hodos.core.nav.Conversation;
import dev.hodos.core.nav.Turn;
import dev.hodos.core.port.Model;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

final class FakeModel implements Model {

  private final Iterator<Turn> turns;
  private final List<Conversation> asked = new ArrayList<>();

  FakeModel(List<Turn> turns) {
    this.turns = List.copyOf(turns).iterator();
  }

  @Override
  public Turn next(Conversation conversation) {
    asked.add(conversation);
    return turns.next();
  }

  List<Conversation> asked() {
    return List.copyOf(asked);
  }
}
