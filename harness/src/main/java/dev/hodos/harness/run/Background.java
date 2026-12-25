package dev.hodos.harness.run;

// Runs a watch beside the sessions until the JVM ends.
@FunctionalInterface
public interface Background {
  void start(Runnable watch);
}
