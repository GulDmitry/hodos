package dev.hodos.harness.run;

import dev.hodos.harness.verb.Loop;

// A mode's whole run: the start, the sessions, the end gate over what they committed, the stop.
// An exception ends the JVM without the stop, so the launcher's restart finds the agents running.
public final class Sessions {

  private static final int OWNER_INTERRUPT = 130;

  private final Loop loop;
  private final Background background;

  public Sessions(Loop loop, Background background) {
    this.loop = loop;
    this.background = background;
  }

  public int run(Invocation invocation) {
    int refused = new Startup(loop.context()).open(invocation);
    if (refused != 0) {
      return refused;
    }
    Companions companions = new Companions(loop, background);
    companions.start();
    boolean interrupted = new SessionLoop(loop).run(invocation.mode());
    // A gate the session already ran on this HEAD is not run again; one it could not run runs here.
    String head = loop.context().ports().repo().head();
    if (!interrupted && loop.context().state().read("gated").filter(head::equals).isEmpty()) {
      loop.endGate().run();
    }
    companions.stop();
    new StopAll(loop).stop();
    return interrupted ? OWNER_INTERRUPT : 0;
  }
}
