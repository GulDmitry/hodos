package dev.hodos.harness.run;

import java.time.Duration;

// What the loop does after a budget read and after a session's end, and the line it says.
final class Verdicts {

  private static final int SPENT = 4;
  private static final int WINDOW_LOW = 3;
  private static final int UNREADABLE = 2;
  private static final Duration CRASH = Duration.ofMinutes(2);

  private Verdicts() {}

  static Next budget(int exit, int sessions) {
    return switch (exit) {
      case 0 -> new Next(Flow.RUN, Duration.ZERO, "");
      case SPENT ->
          new Next(
              Flow.STOP,
              Duration.ZERO,
              "hodos-loop: budget spent or weekly limit low; stopped after "
                  + sessions
                  + " session(s).");
      // The window's reset is read again every 15 min until it comes.
      case WINDOW_LOW ->
          new Next(
              Flow.WAIT,
              Duration.ofMinutes(15),
              "hodos-loop: session window low; re-checking in 15 min.");
      case UNREADABLE ->
          new Next(
              Flow.WAIT,
              Duration.ofMinutes(10),
              "hodos-loop: the budget could not be read (exit 2); re-checking in 10 min.");
      default ->
          new Next(
              Flow.WAIT,
              Duration.ofHours(1),
              "hodos-loop: budget exit " + exit + " (unknown); re-checking in 1 h.");
    };
  }

  static Next sessionEnd(boolean done, boolean handedOff, Duration lasted) {
    if (done) {
      return new Next(Flow.STOP, Duration.ZERO, "");
    }
    if (handedOff) {
      return new Next(Flow.RUN, Duration.ZERO, "");
    }
    if (lasted.compareTo(CRASH) < 0) {
      return new Next(
          Flow.STOP,
          Duration.ZERO,
          "hodos-loop: the session ended within 2 min without a hand-off; stopped.");
    }
    return new Next(
        Flow.RUN,
        Duration.ZERO,
        "hodos-loop: the session ended without a hand-off; the next one starts while the budget"
            + " lasts.");
  }

  enum Flow {
    RUN,
    WAIT,
    STOP
  }

  record Next(Flow flow, Duration pause, String message) {}
}
