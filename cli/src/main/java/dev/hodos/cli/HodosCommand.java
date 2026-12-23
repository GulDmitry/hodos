package dev.hodos.cli;

import picocli.CommandLine.Command;

@Command(
    name = "hodos",
    description = "Gates for specifications that AI agents work from.",
    mixinStandardHelpOptions = true,
    versionProvider = ManifestVersion.class,
    subcommands = {
      CheckCommand.class,
      ProfileCommand.class,
      IndexCommand.class,
      ExportCommand.class
    })
final class HodosCommand {}
