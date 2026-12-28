package dev.hodos.buildtools;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.util.Optional;
import java.util.stream.Collectors;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

final class LauncherRun implements TestRun {

  private final Launcher launcher;

  LauncherRun(Launcher launcher) {
    this.launcher = launcher;
  }

  @Override
  public Optional<String> once(String testClass) {
    SummaryGeneratingListener listener = new SummaryGeneratingListener();
    launcher.execute(
        LauncherDiscoveryRequestBuilder.request().selectors(selectClass(testClass)).build(),
        listener);
    TestExecutionSummary summary = listener.getSummary();
    if (summary.getTestsFoundCount() == 0) {
      return Optional.of("no test found in " + testClass);
    }
    return summary.getFailures().isEmpty()
        ? Optional.empty()
        : Optional.of(
            summary.getFailures().stream()
                .map(failure ->
                    failure.getTestIdentifier().getDisplayName() + ": " + failure.getException())
                .collect(Collectors.joining("; ")));
  }
}
