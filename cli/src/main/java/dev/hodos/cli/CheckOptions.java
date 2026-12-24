package dev.hodos.cli;

import java.nio.file.Path;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command
final class CheckOptions {

  @Parameters(
      index = "0",
      defaultValue = ".",
      paramLabel = "<directory>",
      description = "The tree to read; the working directory when left out.")
  private Path root = Path.of(".");

  @Option(
      names = "--format",
      defaultValue = "human",
      paramLabel = "<format>",
      description =
          "human: one finding per line; json: one JSON document; sarif: one SARIF 2.1.0 log, for"
              + " a command reporting findings. Default: ${DEFAULT-VALUE}.")
  private ReportFormat format = ReportFormat.HUMAN;

  Path root() {
    return root;
  }

  ReportFormat format() {
    return format;
  }
}
