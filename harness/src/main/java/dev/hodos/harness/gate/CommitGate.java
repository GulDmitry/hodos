package dev.hodos.harness.gate;

import dev.hodos.harness.launch.Pace;
import dev.hodos.harness.launch.PaceFile;
import dev.hodos.harness.verb.Context;
import java.util.List;

// The last green commit gate outlives a loop: commits an earlier loop left ungated stay in the
// next batch.
public final class CommitGate {

  private static final String GATED = "commit-gated";

  private final Context context;
  private final Suites suites;

  public CommitGate(Context context) {
    this.context = context;
    this.suites = new Suites(context);
  }

  public int run(List<String> named) {
    String head = context.ports().repo().head();
    List<String> chosen = named.isEmpty() ? defaultSuites() : named;
    int exit = suites.run("Commit gate", context.repository(), chosen);
    if (exit == 0) {
      context.state().write(GATED, head + "\n");
    }
    return exit;
  }

  private List<String> defaultSuites() {
    List<String> turbo = context.config().turboCommitGateSuites();
    boolean quick = new PaceFile(context.state()).read() == Pace.TURBO && !turbo.isEmpty();
    return quick ? turbo : context.config().commitGateSuites();
  }

  public String batchStart() {
    return context.state().read(GATED).orElseGet(() -> context.ports().repo().head());
  }
}
