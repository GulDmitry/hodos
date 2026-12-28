package dev.hodos.cli;

import java.util.Set;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

@Command(mixinStandardHelpOptions = true)
final class GateCommand implements Callable<Integer> {

  private final String gate;

  @Mixin private final CheckOptions options = new CheckOptions();

  @Spec private CommandSpec spec;

  GateCommand(String gate) {
    this.gate = gate;
  }

  @Override
  public Integer call() {
    return new CheckRun(spec, options).run(Set.of(gate), false);
  }
}
