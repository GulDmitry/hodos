package dev.hodos.cli;

import picocli.CommandLine.Command;

@Command(
    name = "org",
    description = "Reads an organization tree of stores.",
    mixinStandardHelpOptions = true,
    subcommands = {
      OrgAcceptCommand.class,
      OrgCoverageCommand.class,
      OrgDraftCommand.class,
      OrgGenerateCommand.class
    })
final class OrgCommand {}
