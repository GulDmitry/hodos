package dev.hodos.harness.fake;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.port.Programs;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class FakePrograms implements Programs {

  private final Outcome outcome;
  private final List<Program> ran = new ArrayList<>();

  public FakePrograms(Outcome outcome) {
    this.outcome = outcome;
  }

  public List<Program> ran() {
    return List.copyOf(ran);
  }

  @Override
  public Outcome run(Program program) {
    ran.add(program);
    return outcome;
  }

  @Override
  public int attached(Program program) {
    ran.add(program);
    return outcome.exit();
  }

  @Override
  public long start(Program program, Path output) {
    ran.add(program);
    return ran.size();
  }
}
