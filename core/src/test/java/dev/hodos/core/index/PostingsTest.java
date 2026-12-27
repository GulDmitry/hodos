package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PostingsTest {

  @Test
  void keptTextOfWordAlreadyInTheNodeAddsToItsCountAndLeavesTheOriginalAlone() {
    Postings original =
        Postings.of(List.of(new Postings.Searched("check#a", "Gates", "gate reading", "", "")));

    Postings grown = original.plus(Map.of("check#a", "gate zebra"));

    assertThat(grown.words().get("gate")).containsEntry("check#a", 4);
    assertThat(grown.words().get("zebra")).containsEntry("check#a", 2);
    assertThat(original.words().get("gate")).containsEntry("check#a", 2);
    assertThat(original.words()).doesNotContainKey("zebra");
  }
}
