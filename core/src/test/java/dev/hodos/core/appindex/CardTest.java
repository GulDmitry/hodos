package dev.hodos.core.appindex;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class CardTest {

  @Test
  void cardsAreFingerprintedByTheirTitlePreconditionsStepsAndStates() {
    assertThat(new TestCardBuilder().title("X").target("POST /x").build().fingerprint())
        .isEqualTo(new TestCardBuilder().title("X").target("POST /x").build().fingerprint())
        .isNotEqualTo(new TestCardBuilder().title("Y").target("POST /x").build().fingerprint())
        .isNotEqualTo(new TestCardBuilder().title("X").target("POST /y").build().fingerprint())
        .hasSize(64);
  }

  @Test
  void appIndexReturnsTheCardByItsIdAndNoneForAnUnknownId() {
    Card held = new TestCardBuilder().title("X").target("POST /x").build();
    AppIndex index = new AppIndex(List.of(held));

    assertThat(index.card("shop#requirement:x")).contains(held);
    assertThat(index.card("shop#requirement:y")).isEmpty();
  }

  @Test
  void bindingIsPrintedAsItsLowerCaseName() {
    assertThat(Binding.OPERATION.label()).isEqualTo("operation");
    assertThat(Binding.ROUTE.label()).isEqualTo("route");
  }
}
