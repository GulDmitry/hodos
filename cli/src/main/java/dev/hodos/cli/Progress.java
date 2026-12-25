package dev.hodos.cli;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.port.SpecTree;
import java.io.PrintWriter;
import java.time.InstantSource;
import java.util.List;
import picocli.CommandLine.Model.CommandSpec;

final class Progress {

  private static final long FLOOR_MILLIS = 2_000;
  private static final String CLEAR = "\r\u001b[2K";

  private final PrintWriter err;
  private final InstantSource clock;
  private final boolean terminal;
  private long startedAt;
  private boolean shown;

  Progress(PrintWriter err, InstantSource clock, boolean terminal) {
    this.err = err;
    this.clock = clock;
    this.terminal = terminal;
  }

  static Progress of(CommandSpec spec) {
    return spec.root().userObject() instanceof HodosCommand root
        ? root.progress()
        : new Progress(spec.commandLine().getErr(), InstantSource.system(), false);
  }

  void start() {
    startedAt = clock.millis();
    shown = false;
  }

  List<Gate> around(List<Gate> gates) {
    return gates.stream().<Gate>map(gate -> new Announcing(gate, this)).toList();
  }

  void finish() {
    if (shown) {
      err.print(CLEAR);
      err.flush();
      shown = false;
    }
  }

  private void announce(String gate) {
    if (terminal && clock.millis() - startedAt >= FLOOR_MILLIS) {
      err.print(CLEAR + "hodos: running gate " + gate + "...");
      err.flush();
      shown = true;
    }
  }

  private record Announcing(Gate gate, Progress progress) implements Gate {

    @Override
    public String id() {
      return gate.id();
    }

    @Override
    public GateResult run(SpecTree tree) {
      progress.announce(gate.id());
      return gate.run(tree);
    }
  }
}
