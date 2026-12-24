package dev.hodos.adapter.agnix;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.port.AgentLint;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AgnixReportTest {

  @Test
  void errorAndWarningAreReadWithFileLineRuleAndMessage() {
    String report =
        """
        {"version": "0.66.2", "files_checked": 2, "diagnostics": [
          {"level": "error", "rule": "CC-MEM-001", "file": "CLAUDE.md", "line": 231, "column": 1,
           "message": "Import target not found: @docs/missing.md", "rule_severity": "HIGH"},
          {"level": "warning", "rule": "CC-MEM-014", "file": "CLAUDE.md", "line": 1, "column": 1,
           "message": "CLAUDE.md has 231 lines", "rule_severity": "MEDIUM"}],
         "summary": {"errors": 1, "warnings": 1, "info": 0}}
        """;

    assertThat(new AgnixReport().read(report))
        .isEqualTo(
            new AgentLint.Answer(
                "agnix",
                Optional.of("0.66.2"),
                List.of(
                    new AgentLint.Diagnostic(
                        "CLAUDE.md",
                        231,
                        "CC-MEM-001",
                        "Import target not found: @docs/missing.md",
                        true),
                    new AgentLint.Diagnostic(
                        "CLAUDE.md", 1, "CC-MEM-014", "CLAUDE.md has 231 lines", false))));
  }

  @Test
  void anInfoDiagnosticIsLeftOut() {
    String report =
        """
        {"version": "0.66.2", "diagnostics": [
          {"level": "info", "rule": "VER-001", "file": "", "line": 1, "column": 1,
           "message": "No tool or spec versions pinned."}]}
        """;

    assertThat(new AgnixReport().read(report).diagnostics()).isEmpty();
  }

  @Test
  void aReportWithNoDiagnosticHoldsItsVersionAlone() {
    assertThat(new AgnixReport().read("{\"version\": \"0.66.2\", \"diagnostics\": []}"))
        .isEqualTo(new AgentLint.Answer("agnix", Optional.of("0.66.2"), List.of()));
  }

  @Test
  void outputThatIsNoReportIsRefusedNamingTheLinterAndItsFirstLine() {
    assertThatThrownBy(
            () -> new AgnixReport().read("error: unexpected argument '--locale'\nUsage: agnix"))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage("agnix printed no report: error: unexpected argument '--locale'");
  }

  @Test
  void aDiagnosticLackingItsRuleIsRefused() {
    assertThatThrownBy(() ->
            new AgnixReport()
                .read(
                    """
                    {"version": "0.66.2", "diagnostics": [
                      {"level": "error", "file": "CLAUDE.md", "line": 1, "message": "m"}]}
                    """))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage("agnix printed no report: {\"version\": \"0.66.2\", \"diagnostics\": [");
  }
}
