package dev.hodos.adapter.mcp;

import dev.hodos.core.page.Answer;
import dev.hodos.core.port.Judging;
import dev.hodos.core.port.Tasking;
import java.util.List;
import java.util.Optional;

final class TestCatalogBuilder {

  private Optional<Judging> judging = Optional.empty();
  private Optional<Tasking> tasking = Optional.empty();

  TestCatalogBuilder judging(Judging value) {
    judging = Optional.of(value);
    return this;
  }

  TestCatalogBuilder tasking(Tasking value) {
    tasking = Optional.of(value);
    return this;
  }

  Catalog build() {
    return new Catalog(
        (_, _, _, _) -> Answer.of(""),
        new Surface("1.0", "", List.of(), List.of()),
        new OptIns(judging, tasking));
  }
}
