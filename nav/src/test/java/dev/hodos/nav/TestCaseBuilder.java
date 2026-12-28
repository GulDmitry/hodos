package dev.hodos.nav;

import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.Origin;
import java.util.List;
import java.util.Optional;

final class TestCaseBuilder {

  private String id = "abc-1";
  private String task = "Which rule holds for links?";
  private List<String> gold = List.of("check#requirement:links-resolve");
  private CaseClass caseClass = CaseClass.SINGLE;
  private Optional<String> corpus = Optional.empty();

  TestCaseBuilder id(String value) {
    id = value;
    return this;
  }

  TestCaseBuilder task(String value) {
    task = value;
    return this;
  }

  TestCaseBuilder gold(CaseClass named, String... ids) {
    caseClass = named;
    gold = List.of(ids);
    return this;
  }

  TestCaseBuilder corpus(String value) {
    corpus = Optional.of(value);
    return this;
  }

  Case build() {
    return new Case(
        id,
        task,
        gold,
        caseClass,
        Optional.of("nav"),
        Optional.empty(),
        new Origin(corpus, Optional.empty(), true));
  }
}
