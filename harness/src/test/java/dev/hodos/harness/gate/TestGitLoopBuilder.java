package dev.hodos.harness.gate;

import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.host.GitRepo;
import dev.hodos.harness.host.HostPrograms;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Path;

public final class TestGitLoopBuilder {

  private final Path repository;

  public TestGitLoopBuilder(Path repository) {
    this.repository = repository;
  }

  public TestLoopBuilder build() {
    HostPrograms programs = new HostPrograms();
    return new TestLoopBuilder(repository)
        .ports(
            new TestPortsBuilder()
                .programs(programs)
                .repo(new GitRepo(programs, repository))
                .build());
  }
}
