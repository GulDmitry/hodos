package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.port.AgentLint;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AgentsGateTest {

  private final FakeSpecTree tree = new FakeSpecTree(new TestGraphBuilder().build(), Set.of());

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "AGENTS.md | 1 | CDX-AG-009 | AGENTS.md is past the byte limit",
        "AGENTS.md | 231 | CC-MEM-001 | Import target not found: @docs/missing.md",
        "agents/skills/b/SKILL.md | 1 | AS-001 | SKILL.md must have YAML frontmatter"
      })
  void aDiagnosticOfTheLinterIsOneFindingNamingItsRule(
      String path, int line, String rule, String message) {
    AgentsGate gate =
        new AgentsGate(
            () ->
                new AgentLint.Answer(
                    "agnix",
                    Optional.of("0.66.2"),
                    List.of(new AgentLint.Diagnostic(path, line, rule, message, true))),
            Optional.empty());

    assertThat(gate.run(tree))
        .isEqualTo(
            GateResult.of(
                List.of(
                    new Finding("agents", path, line, message + " (agnix " + rule + ")", false))));
  }

  @Test
  void aWarningOfTheLinterIsAdvisory() {
    AgentsGate gate =
        new AgentsGate(
            () ->
                new AgentLint.Answer(
                    "agnix",
                    Optional.of("0.66.2"),
                    List.of(
                        new AgentLint.Diagnostic(
                            "AGENTS.md", 1, "CC-MEM-014", "AGENTS.md has 231 lines", false))),
            Optional.empty());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "agents", "AGENTS.md", 1, "AGENTS.md has 231 lines (agnix CC-MEM-014)", true));
  }

  @Test
  void aLinterPastItsLimitGivesOneNoticeNamingTheLimitNotTheMissingProgram() {
    AgentsGate gate =
        new AgentsGate(
            () -> new AgentLint.Answer("agnix", Optional.empty(), List.of(), true),
            Optional.empty());

    assertThat(gate.run(tree))
        .isEqualTo(
            new GateResult(
                List.of(), List.of("the agents gate did not finish: agnix passed its time limit")));
  }

  @Test
  void withoutLinterTheGateGivesOneNoticeAndNoFinding() {
    AgentsGate gate =
        new AgentsGate(
            () -> new AgentLint.Answer("agnix", Optional.empty(), List.of()), Optional.empty());

    assertThat(gate.run(tree))
        .isEqualTo(
            new GateResult(
                List.of(), List.of("the agents gate did not run: no agnix on the PATH")));
  }

  @Test
  void diagnosticsInAnyOrderGiveTheSameFindings() {
    AgentLint.Diagnostic skill =
        new AgentLint.Diagnostic("agents/skills/b/SKILL.md", 1, "AS-001", "no front matter", true);
    AgentLint.Diagnostic limit =
        new AgentLint.Diagnostic("AGENTS.md", 1, "CC-MEM-014", "too long", false);
    AgentLint.Diagnostic sameLine =
        new AgentLint.Diagnostic("AGENTS.md", 1, "CC-MEM-005", "generic", false);
    AgentLint.Diagnostic later =
        new AgentLint.Diagnostic("AGENTS.md", 9, "CC-MEM-001", "no import", true);

    assertThat(
            new AgentsGate(
                    () ->
                        new AgentLint.Answer(
                            "agnix", Optional.of("0.66.2"), List.of(later, limit, sameLine, skill)),
                    Optional.empty())
                .run(tree))
        .isEqualTo(
            new AgentsGate(
                    () ->
                        new AgentLint.Answer(
                            "agnix", Optional.of("0.66.2"), List.of(skill, sameLine, limit, later)),
                    Optional.empty())
                .run(tree));
  }

  @Test
  void theGateIsNamedAgents() {
    assertThat(
            new AgentsGate(
                    () -> new AgentLint.Answer("agnix", Optional.empty(), List.of()),
                    Optional.empty())
                .id())
        .isEqualTo("agents");
  }

  @Nested
  class Pins {

    @Test
    void aPinnedLinterPastItsLimitIsOneNoticeAndNoFinding() {
      AgentsGate gate =
          new AgentsGate(
              () -> new AgentLint.Answer("agnix", Optional.empty(), List.of(), true),
              Optional.of("0.66.2"));

      assertThat(gate.run(tree))
          .isEqualTo(
              new GateResult(
                  List.of(),
                  List.of("the agents gate did not finish: agnix passed its time limit")));
    }

    @Test
    void aPinnedLinterFailingWithNoReportIsOneNoticeNamingItsLineAndNoFinding() {
      AgentsGate gate =
          new AgentsGate(
              () ->
                  new AgentLint.Answer(
                      "agnix",
                      Optional.empty(),
                      List.of(),
                      false,
                      Optional.of("cannot read the root")),
              Optional.of("0.66.2"));

      assertThat(gate.run(tree))
          .isEqualTo(
              new GateResult(
                  List.of(),
                  List.of("the agents gate did not run: agnix failed: cannot read the root")));
    }

    @Test
    void aLinterOfAnotherVersionThanThePinIsOneFinding() {
      AgentsGate gate =
          new AgentsGate(
              () -> new AgentLint.Answer("agnix", Optional.of("0.67.0"), List.of()),
              Optional.of("0.66.2"));

      assertThat(gate.run(tree))
          .isEqualTo(
              GateResult.of(
                  List.of(
                      new Finding(
                          "agents",
                          "hodos.yml",
                          1,
                          "`agents.version` pins agnix `0.66.2`, but agnix `0.67.0` ran"))));
    }

    @Test
    void aLinterOfThePinnedVersionGivesNoFindingAndNoNotice() {
      AgentsGate gate =
          new AgentsGate(
              () -> new AgentLint.Answer("agnix", Optional.of("0.66.2"), List.of()),
              Optional.of("0.66.2"));

      assertThat(gate.run(tree)).isEqualTo(GateResult.of(List.of()));
    }

    @Test
    void aPinWithNoLinterIsOneFinding() {
      AgentsGate gate =
          new AgentsGate(
              () -> new AgentLint.Answer("agnix", Optional.empty(), List.of()),
              Optional.of("0.66.2"));

      assertThat(gate.run(tree))
          .isEqualTo(
              GateResult.of(
                  List.of(
                      new Finding(
                          "agents",
                          "hodos.yml",
                          1,
                          "`agents.version` pins agnix `0.66.2`, but no agnix is on the PATH"))));
    }
  }
}
