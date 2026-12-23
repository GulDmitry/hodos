package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class CheckScopeTest {

  private final CodeBase codeBase = new CodeBase();

  @Test
  void everySourceSetOfEveryModuleRunsTheWholeCheckChain() {
    List<String> chain =
        List.of(
            "werror",
            "errorprone",
            "nullaway",
            "spotless",
            "checkstyle",
            "pmd",
            "cpd",
            "class-branches");

    assertThat(codeBase.sourceRoots())
        .contains("core/src/main/java", "cli/src/test/java")
        .allSatisfy(sourceRoot ->
            assertThat(codeBase.checksBySourceRoot().get(sourceRoot))
                .as(sourceRoot)
                .containsExactlyInAnyOrderElementsOf(chain));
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
