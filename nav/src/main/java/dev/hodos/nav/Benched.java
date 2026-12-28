package dev.hodos.nav;

import java.util.List;

public record Benched(String corpus, List<ArmTools> arms) {

  public Benched {
    arms = List.copyOf(arms);
  }
}
