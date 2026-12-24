package dev.hodos.core.nav;

import java.util.List;
import java.util.Optional;

public record Case(
    String id,
    String task,
    List<String> gold,
    CaseClass caseClass,
    Optional<String> owes,
    Optional<String> gap,
    Origin origin) {

  public Case {
    gold = List.copyOf(gold);
  }
}
