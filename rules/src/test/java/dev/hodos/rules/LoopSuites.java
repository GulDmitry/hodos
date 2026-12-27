package dev.hodos.rules;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Pattern;

final class LoopSuites {

  static final Pattern PROJECT_TASK = Pattern.compile("^:([\\w-]+)(?::[\\w-]+)+(?: .*)?$");
  static final Pattern TESTS_FILTER = Pattern.compile("--tests ([\\w.]+)\\.\\*");

  private final CodeBase codeBase;

  LoopSuites(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  List<String> suites() throws IOException {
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
