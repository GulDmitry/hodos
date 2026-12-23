package dev.hodos.cli;

import picocli.CommandLine.Command;

@Command(
    name = "check",
    description = "Runs the deterministic gates over a tree of specifications.",
    mixinStandardHelpOptions = true,
    subcommands = CheckLinksCommand.class)
final class CheckCommand {}
