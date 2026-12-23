package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CheckScopeTest {

  private final CodeBase codeBase = new CodeBase();

  @Test
  void everySourceSetOfEveryModuleIsCompiledFormattedAndLinted() {
    assertThat(codeBase.sourceRoots())
        .contains("core/src/main/java", "cli/src/test/java")
        .allSatisfy(sourceRoot ->
            assertThat(codeBase.checksBySourceRoot().get(sourceRoot))
                .as(sourceRoot)
                .containsExactlyInAnyOrder(
                    "werror", "errorprone", "nullaway", "spotless", "checkstyle", "pmd"));
  }

  @Test
  void everySourceSetOfEveryModuleIsReadByTheRuleTests() {
    assertThat(codeBase.sourceRoots())
        .allSatisfy(sourceRoot ->
            assertThat(codeBase.classDirectories())
                .as(sourceRoot)
                .anyMatch(directory ->
                    directory.endsWith(
                        sourceRoot.replaceFirst("/src/(\\w+)/java", "/build/classes/java/$1"))));
  }
}
