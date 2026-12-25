package dev.hodos.cli;

import picocli.CommandLine.Command;

@Command(
    name = "hodos",
    description = "Gates for specifications that AI agents work from.",
    mixinStandardHelpOptions = true,
    versionProvider = ManifestVersion.class,
    subcommands = {
      CheckCommand.class,
      DiffCommand.class,
      ImpactCommand.class,
      AdviseCommand.class,
      ReviewCommand.class,
      ProfileCommand.class,
      IndexCommand.class,
      AppIndexCommand.class,
      RouteCommand.class,
      SearchCommand.class,
      OpenCommand.class,
      NeighboursCommand.class,
      NavCommand.class,
      ProofCommand.class,
      ExportCommand.class,
      McpCommand.class,
      ServeCommand.class,
      SourceCommand.class
    })
final class HodosCommand {}
