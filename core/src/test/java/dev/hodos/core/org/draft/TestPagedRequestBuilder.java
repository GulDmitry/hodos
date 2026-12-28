package dev.hodos.core.org.draft;

import dev.hodos.core.port.FakeSpecFormat;
import java.util.List;

// A request for capability c over a fact page, capped at 300 tokens, with no cited parts.
final class TestPagedRequestBuilder {

  private final String page;

  TestPagedRequestBuilder(String page) {
    this.page = page;
  }

  DraftRequest build() {
    return new DraftRequest(
        "c",
        page,
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        300,
        new FakeSpecFormat("### Requirement:"));
  }
}
