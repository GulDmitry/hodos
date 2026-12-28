package dev.hodos.harness.fake;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.port.Programs;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Answers each command line, its words joined by spaces, from the script, else exit 0; each run
// moves the clock by the given time.
public final class FakeScriptedPrograms implements Programs {

  private static final Outcome GREEN = new Outcome(0, "", "", false);

  private final Map<String, Outcome> script;
  private final FakeClock clock;
  private final Duration each;
  private final List<Program> ran = new ArrayList<>();

  public FakeScriptedPrograms(Map<String, Outcome> script, FakeClock clock, Duration each) {
    this.script = Map.copyOf(script);
    this.clock = clock;
    this.each = each;
  }

  public List<Program> ran() {
    return List.copyOf(ran);
  }

  @Override
  public Outcome run(Program program) {
    ran.add(program);
    clock.pause(each);
    return script.getOrDefault(String.join(" ", program.command()), GREEN);
  }

  @Override
  public int attached(Program program) {
    return run(program).exit();
  }

  @Override
  public long start(Program program, Path output) {
    run(program);
    return ran.size();
  }
}
