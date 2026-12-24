package dev.hodos.nav.ablate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public record Sample(double rate, long seed) {

  public <T> List<T> of(List<T> items) {
    List<T> shuffled = new ArrayList<>(items);
    Collections.shuffle(shuffled, new Random(seed));
    int count = items.isEmpty() ? 0 : Math.max(1, (int) Math.round(rate * items.size()));
    return List.copyOf(shuffled.subList(0, count));
  }
}
