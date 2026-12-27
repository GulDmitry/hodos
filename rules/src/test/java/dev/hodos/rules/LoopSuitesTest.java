package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class LoopSuitesTest {

  private final CodeBase codeBase;

  LoopSuitesTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void whenASuiteNamesAProjectPathThenSettingsIncludesThatProject() throws IOException {
    String settings = codeBase.text("settings.gradle");
    List<String> missing = new ArrayList<>();

    for (String suite : new LoopSuites(codeBase).suites()) {
      Matcher project = LoopSuites.PROJECT_TASK.matcher(suite);
      if (project.matches() && !settings.contains("include '" + project.group(1) + "'")) {
        missing.add(suite);
      }
    }

    assertThat(missing).isEmpty();
  }

  @Test
  void whenASuiteFiltersTestsByPackageThenThePackageExistsUnderThatProjectsTestSources()
      throws IOException {
    List<String> missing = new ArrayList<>();

    for (String suite : new LoopSuites(codeBase).suites()) {
      Matcher project = LoopSuites.PROJECT_TASK.matcher(suite);
      Matcher filter = LoopSuites.TESTS_FILTER.matcher(suite);
      if (project.matches() && filter.find()) {
        String directory = project.group(1) + "/src/test/java/" + filter.group(1).replace('.', '/');
        if (!codeBase.isDirectory(directory)) {
          missing.add(suite);
        }
      }
    }

    assertThat(missing).isEmpty();
  }
}
