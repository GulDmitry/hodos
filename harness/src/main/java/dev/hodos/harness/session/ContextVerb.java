package dev.hodos.harness.session;

import dev.hodos.harness.verb.Loop;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--context", aliases = "-c")
public final class ContextVerb implements Callable<Integer> {

  private final Loop loop;

  public ContextVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    LoopSession session = new LoopSession(loop);
    Optional<Transcript> transcript = session.transcript();
    if (transcript.isEmpty()) {
      return session.refuse(
          "--context",
          "no transcript of the loop's session `"
              + session.sessionId()
              + "`, named in "
              + loop.context().state().file("session"),
          2);
    }
    loop.context().terminal().out().println(new ContextLine(loop).of(transcript.get()));
    loop.context().terminal().out().flush();
    return 0;
  }
}
