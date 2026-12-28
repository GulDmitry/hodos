package dev.hodos.proof;

import dev.hodos.core.port.TestRun;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

final class FakeTestRun implements TestRun {

  private final Map<String, List<String>> paths;
  private final Map<String, Report> reports;
  private final List<String> ran = new ArrayList<>();

  FakeTestRun(Map<String, List<String>> paths, Map<String, Report> reports) {
    this.paths = Map.copyOf(paths);
    this.reports = Map.copyOf(reports);
  }

  @Override
  public List<String> paths(String diff) {
    return Objects.requireNonNull(paths.get(diff));
  }

  @Override
  public Report run(String diff) {
    ran.add(diff);
    return Objects.requireNonNull(reports.get(diff));
  }

  List<String> ran() {
    return List.copyOf(ran);
  }
}
