package dev.hodos.loop.run;

import dev.hodos.loop.verb.Loop;

public final class Sessions {

  private final Loop loop;

  public Sessions(Loop loop) {
    this.loop = loop;
  }

  public int run(Invocation invocation) {
    return loop.context().terminal().notBuilt(invocation.mode());
  }
}
