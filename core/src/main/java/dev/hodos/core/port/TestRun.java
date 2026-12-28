package dev.hodos.core.port;

import java.util.List;

/**
 * The tests a tree's configured command runs, always in a copy of the tree, never in the tree. A
 * unified diff names its paths relative to the tree's root; an empty diff runs the copy unchanged.
 * A test is named by its class and method, {@code Class#method}, as the reports it writes name it.
 */
public interface TestRun {

  /** The paths a unified diff changes; empty when the text is no diff. */
  List<String> paths(String diff);

  Report run(String diff);

  /** Its tests ran, or the diff did not apply, the code did not compile or the time ran out. */
  enum Ending {
    RAN,
    NOT_APPLIED,
    NOT_COMPILED,
    TIMED_OUT
  }

  record Report(Ending ending, List<Result> tests) {

    public Report {
      tests = List.copyOf(tests);
    }

    public List<String> failed() {
      return tests.stream().filter(Result::failed).map(Result::test).toList();
    }
  }

  record Result(String test, boolean failed) {}
}
