package dev.hodos.adapter.agnix;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.port.AgentLint;
import java.util.List;
import java.util.Optional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

final class AgnixReport {

  static final String LINTER = "agnix";

  private final JsonMapper mapper =
      JsonMapper.builder()
          .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
          .enable(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
          .build();

  AgentLint.Answer read(String text) {
    Report report;
    try {
      report = mapper.readValue(text, Report.class);
    } catch (JacksonException e) {
      throw new ConfigurationException(
          LINTER + " printed no report: " + text.lines().findFirst().orElse(""), e);
    }
    return new AgentLint.Answer(
        LINTER,
        Optional.of(report.version()),
        report.diagnostics().stream()
            .filter(diagnostic -> !"info".equals(diagnostic.level()))
            .map(diagnostic ->
                new AgentLint.Diagnostic(
                    diagnostic.file(),
                    diagnostic.line(),
                    diagnostic.rule(),
                    diagnostic.message(),
                    "error".equals(diagnostic.level())))
            .toList());
  }

  private record Report(String version, List<Diagnostic> diagnostics) {}

  private record Diagnostic(String level, String rule, String file, int line, String message) {}
}
