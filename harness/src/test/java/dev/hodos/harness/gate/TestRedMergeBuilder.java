package dev.hodos.harness.gate;

import dev.hodos.harness.fake.FakeBoard;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import picocli.CommandLine;

final class TestRedMergeBuilder {

  private final Path repository;

  TestRedMergeBuilder(Path repository) {
    this.repository = repository;
  }

  List<String> redMerge(FakeBoard board, Map<String, Outcome> git, String... branches) {
    FakeClock clock = new FakeClock(Instant.parse("2026-01-05T08:00:00Z"));
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(
                repository.resolve("gradlew") + " compileJava compileTestJava -q",
                new Outcome(1, "", "", false)),
            clock,
            Duration.ZERO);
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(FakeRepo.scripted("0000000", "release", List.of(), git))
                    .board(board)
                    .clock(clock)
                    .build());

    new CommandLine(new MergeVerb(loop.build())).execute(branches);

    return board.notes();
  }
}
