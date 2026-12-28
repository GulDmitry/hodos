package dev.hodos.adapter.profile.manifest;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigInteger;
import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PrefixTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          requirement | billing/07-notes.md        | R1                   | true
          requirement | billing/07-notes.md        | R20                  | true
          requirement | billing/deltas/refund.md   | R12                  | true
          requirement | billing/07-notes.md        | R0                   | false
          requirement | billing/07-notes.md        | R21                  | false
          requirement | billing/07-notes.md        | R                    | false
          requirement | billing/07-notes.md        | R1a                  | false
          requirement | billing/07-notes.md        | UC3                  | false
          requirement | billing/07-notes.md        | R9223372036854775808 | false
          requirement | shipping/07-notes.md       | R12                  | false
          decision    | billing/07-notes.md        | R12                  | false
          """)
  void prefixOwnsAnIdOfItsNamespaceAndFolderInsideItsRange(
      String namespace, String file, String id, boolean owned) {
    assertThat(
            new Prefix(
                    "requirement",
                    "billing/",
                    "R",
                    Optional.of(BigInteger.ONE),
                    Optional.of(BigInteger.valueOf(20)),
                    Optional.of("billing/03-rules.md"))
                .owns(namespace, file, id))
        .isEqualTo(owned);
  }
}
