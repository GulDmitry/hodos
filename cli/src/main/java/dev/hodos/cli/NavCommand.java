package dev.hodos.cli;

import picocli.CommandLine.Command;

@Command(
    name = "nav",
    description = "Measures how a model finds the requirements a task needs.",
    mixinStandardHelpOptions = true,
    subcommands = {
      NavRunCommand.class,
      NavDraftCommand.class,
      NavBenchCommand.class,
      NavScoreCommand.class,
      NavCeilingCommand.class,
      NavAblateCommand.class
    })
final class NavCommand {}
