package dev.hodos.cli;

import picocli.CommandLine.Command;

@Command(
    name = "export",
    description = "Prints the compiled index in a shape another tool reads.",
    mixinStandardHelpOptions = true,
    subcommands = ExportLlmsTxtCommand.class)
final class ExportCommand {}
