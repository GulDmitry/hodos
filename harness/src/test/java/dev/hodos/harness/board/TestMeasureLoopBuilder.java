package dev.hodos.harness.board;

import dev.hodos.harness.fake.FakeBoard;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

final class TestMeasureLoopBuilder {

  private final Path repository;
  private final FakeClock clock = new FakeClock(Instant.parse("2026-12-27T10:00:00Z"));
  private FakeBoard board = new FakeBoard(Map.of());
  private FakeScriptedPrograms programs = scripted(Map.of());

  TestMeasureLoopBuilder(Path repository) {
    this.repository = repository;
  }

  // The task notes hold the line "gate time" to run `echo hi`, then the notes given.
  TestMeasureLoopBuilder task(String more) throws IOException {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-7 - t.md"),
        "<!-- SECTION:NOTES:BEGIN -->\n"
            + "Measure later: gate time | run: echo hi | page: docs/measurements/runtime.md\n"
            + more
            + "<!-- SECTION:NOTES:END -->\n");
    return this;
  }

  TestMeasureLoopBuilder echoing() {
    programs = scripted(Map.of("sh -c echo hi", new Outcome(0, "hi\n", "", false)));
    return this;
  }

  TestMeasureLoopBuilder board(FakeBoard board) {
    this.board = board;
    return this;
  }

  private FakeScriptedPrograms scripted(Map<String, Outcome> answers) {
    return new FakeScriptedPrograms(answers, clock, Duration.ofSeconds(7));
  }

  FakeScriptedPrograms programs() {
    return programs;
  }

  TestLoopBuilder build() {
    return new TestLoopBuilder(repository)
        .ports(new TestPortsBuilder().clock(clock).programs(programs).board(board).build());
  }
}
