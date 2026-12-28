package dev.hodos.nav.ablate;

import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.Origin;
import java.util.List;
import java.util.Optional;

final class TestRankedCaseBuilder {

  Case ask(String id, String task, String gold) {
    return new Case(
        id,
        task,
        List.of(gold),
        CaseClass.SINGLE,
        Optional.of("nav"),
        Optional.empty(),
        new Origin(Optional.empty(), Optional.empty(), true));
  }
}
