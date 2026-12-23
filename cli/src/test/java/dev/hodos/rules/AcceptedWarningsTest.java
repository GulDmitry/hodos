package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AcceptedWarningsTest {

  private final CodeBase codeBase = new CodeBase();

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
