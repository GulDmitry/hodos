package dev.hodos.harness.run;

public final class DaemonThreads implements Background {

  // A watch beside the sessions is a daemon platform thread by design.
  @SuppressWarnings("PMD.DoNotUseThreads")
  @Override
  public void start(Runnable watch) {
    Thread.ofPlatform().daemon().start(watch);
  }
}
