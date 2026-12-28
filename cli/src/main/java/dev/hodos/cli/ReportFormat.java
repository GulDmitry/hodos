package dev.hodos.cli;

import picocli.CommandLine;
import picocli.CommandLine.ParameterException;

enum ReportFormat {
  HUMAN,
  JSON,
  SARIF;

  ReportFormat withoutFindings(CommandLine line) {
    if (this == SARIF) {
      throw new ParameterException(
          line, "--format sarif reports findings: hodos check, one of its gates or check meaning");
    }
    return this;
  }
}
