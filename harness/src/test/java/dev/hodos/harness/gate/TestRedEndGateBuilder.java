package dev.hodos.harness.gate;

import dev.hodos.harness.fake.FakeBoard;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

final class TestRedEndGateBuilder {

  static final String RANGE = "log --format=%h%x09%s @{upstream}..HEAD";
  static final String HEAD_ONLY = "log --format=%h%x09%s -1";

  private final Path repository;
  private final StringWriter terminal = new StringWriter();
  private final FakeClock clock = new FakeClock(Instant.parse("2026-01-05T08:00:00Z"));

  TestRedEndGateBuilder(Path repository) {
    this.repository = repository;
  }

  List<String> redEndGate(FakeBoard board, Map<String, Outcome> git) {
    new Suites(
            new TestContextBuilder(repository)
                .ports(
                    new TestPortsBuilder()
                        .programs(
                            new FakeScriptedPrograms(
                                Map.of(
                                    repository.resolve("gradlew") + " gate",
                                    new Outcome(1, "", "", false)),
                                clock,
                                Duration.ZERO))
                        .repo(FakeRepo.scripted("0000000", "release", List.of(), git))
                        .board(board)
                        .clock(clock)
                        .build())
                .build(terminal))
        .run("End gate", repository, List.of("gate"));
    return board.notes();
  }
}
