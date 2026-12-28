package dev.hodos.harness.gate;

import dev.hodos.harness.verb.Loop;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Command(name = "--commit-gate", aliases = "-G")
public final class CommitGateVerb implements Callable<Integer> {

  private final Loop loop;

  @Parameters private List<String> suites = new ArrayList<>();

  public CommitGateVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return new CommitGate(loop.context()).run(suites);
  }
}
