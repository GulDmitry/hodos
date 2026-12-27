package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class FormatNamesTest {

  private final CodeBase codeBase;

  FormatNamesTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void whenIdentifierOrLiteralOfCoreOrCheckNamesFormatVendorOrLanguageThenTheRuleFails() {
    assertThat(
            new FormatNamings(codeBase.text("gradle/format-names.txt"), codeBase.sourceRoots())
                .found())
        .as("a format, vendor or language named in core or check; it belongs in adapter")
        .isEmpty();
  }
}
