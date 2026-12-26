package dev.hodos.adapter.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.index.Answer;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CatalogTest {

  @Test
  void taskWithSixIdsIsRefusedNamingTheLimitOfFive() {
    Catalog catalog =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(Optional.empty(), Optional.of(new FakeTasking())));

    Optional<Answer> answer = catalog.call("task", Map.of("id", Collections.nCopies(6, "a")));

    assertThat(answer)
        .get()
        .extracting(Answer::refusal)
        .isEqualTo(Optional.of("`task` takes at most 5 of `id`, not 6"));
  }
}
