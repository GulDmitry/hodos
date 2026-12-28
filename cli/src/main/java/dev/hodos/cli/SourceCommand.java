package dev.hodos.cli;

import picocli.CommandLine.Command;

@Command(
    name = "source",
    description = "Keeps the git sources a server reads.",
    mixinStandardHelpOptions = true,
    subcommands = SourceRefreshCommand.class)
final class SourceCommand {}
