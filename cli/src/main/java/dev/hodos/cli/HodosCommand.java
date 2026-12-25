package dev.hodos.cli;

import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.HelpCommand;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

@Command(
    name = "hodos",
    description = "Gates for specifications that AI agents work from.",
    mixinStandardHelpOptions = true,
    usageHelpAutoWidth = true,
    sortOptions = false,
    exitCodeListHeading = "%nExit codes:%n",
    exitCodeList = {
      "0:No finding, or the command succeeded.",
      "1:A finding, or the command failed.",
      "2:The command line was wrong."
    },
    footerHeading = "%nExamples:%n",
    footer = {
      "  hodos check .",
      "  hodos route \"<task>\"",
      "  hodos mcp --tree .",
      "",
      "Documentation: https://github.com/GulDmitry/hodos/blob/main/docs/usage.md"
    },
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
      OrgCommand.class,
      ProofCommand.class,
      ExportCommand.class,
      McpCommand.class,
      ServeCommand.class,
      SourceCommand.class,
      HelpCommand.class
    })
final class HodosCommand implements Callable<Integer> {

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    spec.commandLine().usage(spec.commandLine().getOut());
    return 0;
  }
}
