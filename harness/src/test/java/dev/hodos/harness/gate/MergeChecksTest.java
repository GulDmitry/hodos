package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.host.GitRepo;
import dev.hodos.harness.host.HostPrograms;
import dev.hodos.harness.host.TestGitRepoBuilder;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class MergeChecksTest {

  @TempDir private Path repository;

  @Test
  void whenMergedBranchBreaksRuleTestThenMergeExitsOneNamesItAndBothPicksStay() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .gradlew(
                "#!/bin/sh\ncase \"$*\" in *dev.hodos.rules*)"
                    + " echo 'RingsTest > coreSeesNothing() FAILED'; exit 1;; esac\nexit 0\n")
            .branch("one", "a.txt", "a", "first")
            .branch("two", "b.txt", "b", "second");
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one", "two");

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal()).contains("merge red: RingsTest > coreSeesNothing()");
    assertThat(git.git("log", "--format=%s", "-2")).isEqualTo("second\nfirst");
  }

  @Test
  void whenTheCompileIsRedThenTheRulePackageDoesNotRun() {
    new TestGitRepoBuilder(repository)
        .gradlew(
            "#!/bin/sh\ncase \"$*\" in *dev.hodos.rules*) echo 'RAN RULES';; *) exit 1;; esac\n")
        .branch("one", "a.txt", "a", "first");
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one");

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal())
        .contains("Merge checks runs now: compileJava compileTestJava -q")
        .doesNotContain("dev.hodos.rules");
  }
}
