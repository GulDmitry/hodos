package dev.hodos.adapter.openapi;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PropertyLinesTest {

  @Test
  void propertyAfterOneHoldingAnArrayOfObjectsKeepsItsOwnLine() {
    String text =
        """
        components:
          schemas:
            Order:
              properties:
                id:
                  allOf:
                    - type: string
                qty:
                  type: integer
        """;

    assertThat(new PropertyLines().of(text))
        .containsEntry("Order.id", 5)
        .containsEntry("Order.qty", 8);
  }
}
