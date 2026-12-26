package dev.hodos.harness.gate;

import dev.hodos.harness.verb.Loop;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Command(name = "--merge", aliases = "-M")
public final class MergeVerb implements Callable<Integer> {

  private final Loop loop;

  @Parameters(arity = "1..*")
  private List<String> branches = new ArrayList<>();

  public MergeVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return new Merge(loop.context()).run(branches);
  }
}
