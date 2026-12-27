package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class LoopSuitesTest {

  private static final Pattern PROJECT_TASK = Pattern.compile("^:([\\w-]+)(?::[\\w-]+)+(?: .*)?$");
  private static final Pattern TESTS_FILTER = Pattern.compile("--tests ([\\w.]+)\\.\\*");

  private final CodeBase codeBase;

  LoopSuitesTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void whenASuiteNamesAProjectPathThenSettingsIncludesThatProject() throws IOException {
    String settings = codeBase.text("settings.gradle");
    List<String> missing = new ArrayList<>();

    for (String suite : suites()) {
      Matcher project = PROJECT_TASK.matcher(suite);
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

    for (String suite : suites()) {
      Matcher project = PROJECT_TASK.matcher(suite);
      Matcher filter = TESTS_FILTER.matcher(suite);
      if (project.matches() && filter.find()) {
        String directory = project.group(1) + "/src/test/java/" + filter.group(1).replace('.', '/');
        if (!codeBase.isDirectory(directory)) {
          missing.add(suite);
        }
      }
    }

    assertThat(missing).isEmpty();
  }

  private List<String> suites() throws IOException {
    Properties properties = new Properties();
    properties.load(new StringReader(codeBase.text("harness/loop.properties")));
    List<String> suites = new ArrayList<>();
    for (String key : properties.stringPropertyNames()) {
      if (key.contains(".suites")) {
        for (String suite : properties.getProperty(key).split(";", -1)) {
          suites.add(suite.strip());
        }
      }
    }
    return suites;
  }
}
