package dev.hodos.core.appindex;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CardTest {

  private static Card card(String title, String target) {
    return new Card(
        "shop#requirement:x",
        title,
        List.of(),
        List.of(
            new Step(
                Binding.OPERATION,
                "#operation:" + target,
                target,
                Optional.empty(),
                Optional.empty(),
                Effect.WRITE,
                "",
                "")),
        List.of());
  }

  @Test
  void cardsAreFingerprintedByTheirTitleAndStepsAlone() {
    assertThat(card("X", "POST /x").fingerprint())
        .isEqualTo(card("X", "POST /x").fingerprint())
        .isNotEqualTo(card("Y", "POST /x").fingerprint())
        .isNotEqualTo(card("X", "POST /y").fingerprint())
        .hasSize(64);
  }

  @Test
  void appIndexReturnsACardByItsIdAndNoneForAnUnknownId() {
    Card held = card("X", "POST /x");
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
