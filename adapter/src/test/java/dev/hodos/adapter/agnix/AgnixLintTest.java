package dev.hodos.adapter.agnix;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.process.Program;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.port.AgentLint;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AgnixLintTest {

  @TempDir private Path root;
  @TempDir private Path bin;

  @Test
  void recordedReportIsReadInPlaceOfRun() throws IOException {
    Files.writeString(
        root.resolve("agnix.json"),
        """
        {"version": "0.66.2", "diagnostics": [{"level": "error", "rule": "AS-001",
          "file": "SKILL.md", "line": 1, "message": "no front matter"}]}
        """);

    assertThat(
            new AgnixLint(
                    root,
                    Optional.of(Path.of("agnix.json")),
                    new Program("agnix", List.of(), Duration.ofMinutes(1)))
                .run())
        .isEqualTo(
            new AgentLint.Answer(
                "agnix",
                Optional.of("0.66.2"),
                List.of(
                    new AgentLint.Diagnostic("SKILL.md", 1, "AS-001", "no front matter", true))));
  }

  @Test
  void aMissingRecordedReportIsRefusedNamingItsPath() {
    AgnixLint lint =
        new AgnixLint(
            root,
            Optional.of(Path.of("agnix.json")),
            new Program("agnix", List.of(), Duration.ofMinutes(1)));

    assertThatThrownBy(lint::run)
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(root.resolve("agnix.json") + ": no recorded agnix report");
  }

  @Test
  void noProgramOnThePathAnswersNoVersion() {
    assertThat(
            new AgnixLint(
                    root,
                    Optional.empty(),
                    new Program("agnix", List.of(bin), Duration.ofMinutes(1)))
                .run())
        .isEqualTo(new AgentLint.Answer("agnix", Optional.empty(), List.of()));
  }

  @Test
  void aRunPastItsLimitAnswersStopped() throws IOException {
    Files.writeString(bin.resolve("agnix"), "#!/bin/sh\nsleep 30\n");
    Files.setPosixFilePermissions(
        bin.resolve("agnix"), PosixFilePermissions.fromString("rwx------"));

    assertThat(
            new AgnixLint(
                    root,
                    Optional.empty(),
                    new Program("agnix", List.of(bin), Duration.ofMillis(100)))
                .run())
        .isEqualTo(new AgentLint.Answer("agnix", Optional.empty(), List.of(), true));
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1})
  void aRunInTheRootIsReadWhetherItExitsZeroOrOne(int exit) throws IOException {
    Files.writeString(root.resolve("CLAUDE.md"), "# Rules\n");
    Files.writeString(
        bin.resolve("agnix"),
        "#!/bin/sh\ntest -f CLAUDE.md || exit 3\n"
            + "printf '{\"version\": \"%s\", \"diagnostics\": []}' \"$*\"\nexit "
            + exit
            + "\n");
    Files.setPosixFilePermissions(
        bin.resolve("agnix"), PosixFilePermissions.fromString("rwx------"));

    assertThat(
            new AgnixLint(
                    root,
                    Optional.empty(),
                    new Program("agnix", List.of(bin), Duration.ofMinutes(1)))
                .run())
        .isEqualTo(
            new AgentLint.Answer(
                "agnix",
                Optional.of("--format json --locale en --ignore-inline-suppressions ."),
                List.of()));
  }

  @Test
  void aRunExitingWithOneAndNoReportAnswersTheFirstLineOfItsStandardError() throws IOException {
    Files.writeString(
        bin.resolve("agnix"), "#!/bin/sh\necho 'no such root' >&2\necho 'second' >&2\nexit 1\n");
    Files.setPosixFilePermissions(
        bin.resolve("agnix"), PosixFilePermissions.fromString("rwx------"));

    assertThat(
            new AgnixLint(
                    root,
                    Optional.empty(),
                    new Program("agnix", List.of(bin), Duration.ofMinutes(1)))
                .run())
        .isEqualTo(
            new AgentLint.Answer(
                "agnix", Optional.empty(), List.of(), false, Optional.of("no such root")));
  }

  @Test
  void aRunExitingWithAnotherCodeIsRefusedNamingTheFirstLineOfItsStandardError()
      throws IOException {
    Files.writeString(
        bin.resolve("agnix"), "#!/bin/sh\necho 'cannot read the root' >&2\necho 'noise'\nexit 2\n");
    Files.setPosixFilePermissions(
        bin.resolve("agnix"), PosixFilePermissions.fromString("rwx------"));
    AgnixLint lint =
        new AgnixLint(
            root, Optional.empty(), new Program("agnix", List.of(bin), Duration.ofMinutes(1)));

    assertThatThrownBy(lint::run)
        .isInstanceOf(ConfigurationException.class)
        .hasMessage("agnix exited 2: cannot read the root");
  }
}
