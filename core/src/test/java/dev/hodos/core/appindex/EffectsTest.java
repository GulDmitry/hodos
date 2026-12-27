package dev.hodos.core.appindex;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EffectsTest {

  @ParameterizedTest
  @CsvSource({
    "GET /orders, READ",
    "HEAD /orders, READ",
    "OPTIONS /orders, READ",
    "POST /orders, WRITE",
    "PUT /orders/{id}, WRITE",
    "PATCH /orders/{id}, WRITE"
  })
  void stepTakesItsEffectFromItsOperationsMethod(String operation, Effect effect) {
    assertThat(new Effects(List.of(), List.of()).of(Binding.OPERATION, operation))
        .isEqualTo(effect);
  }

  @Test
  void operationUnderAnOutwardGlobIsOutwardAndMarkedForConfirmation() {
    Effect effect =
        new Effects(List.of("POST /orders/*/send"), List.of())
            .of(Binding.OPERATION, "POST /orders/{id}/send");

    assertThat(effect).isEqualTo(Effect.OUTWARD);
    assertThat(effect.confirmed()).isTrue();
  }

  @Test
  void deleteIsIrreversibleAndMarkedForConfirmation() {
    Effect effect = new Effects(List.of(), List.of()).of(Binding.OPERATION, "DELETE /carts/{id}");

    assertThat(effect).isEqualTo(Effect.IRREVERSIBLE);
    assertThat(effect.confirmed()).isTrue();
  }

  @Test
  void readAndWriteNeedNoConfirmation() {
    assertThat(Effect.READ.confirmed()).isFalse();
    assertThat(Effect.WRITE.confirmed()).isFalse();
  }

  @Test
  void operationUnderAnIrreversibleGlobIsIrreversibleAndOneBesideItIsNot() {
    Effects effects = new Effects(List.of("POST /orders/*/send"), List.of("POST /orders/*/purge"));

    assertThat(effects.of(Binding.OPERATION, "POST /orders/{id}/purge"))
        .isEqualTo(Effect.IRREVERSIBLE);
    assertThat(effects.of(Binding.OPERATION, "POST /orders/{id}/send")).isEqualTo(Effect.OUTWARD);
    assertThat(effects.of(Binding.OPERATION, "POST /orders")).isEqualTo(Effect.WRITE);
  }
}
