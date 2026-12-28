package dev.hodos.core.appindex;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** What a user or a tester can do in an application: its cards sorted by id. */
public record AppIndex(List<Card> cards) {

  public AppIndex {
    cards = cards.stream().sorted(Comparator.comparing(Card::id)).toList();
  }

  public Optional<Card> card(String id) {
    return cards.stream().filter(card -> card.id().equals(id)).findFirst();
  }
}
