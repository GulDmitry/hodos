package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class AcceptedWarningsTest {

  private final CodeBase codeBase;

  AcceptedWarningsTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void everyAcceptedWarningNamesTheVersionInUseAndWhatEndsIt() {
    String catalog = codeBase.text("gradle/libs.versions.toml");

    assertThat(codeBase.text("build-logic/accepted-warnings.txt").lines())
        .filteredOn(row -> !row.startsWith("#"))
        .isNotEmpty()
        .allSatisfy(row -> {
          assertThat(row).matches("\\S[^|]* \\| [\\w.-]+:[\\w.-]+ \\| \\S.*");
          assertThat(catalog)
              .contains(row.split(" \\| ", -1)[1].replaceFirst(":(.*)", " = \"$1\""));
        });
  }
}
