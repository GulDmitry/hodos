package dev.hodos.harness.run;

public final class DaemonThreads implements Background {

  @Override
  public void start(Runnable watch) {
    Thread.ofPlatform().daemon().start(watch);
  }
}
