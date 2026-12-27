package dev.hodos.cli;

import java.io.File;
import java.io.PrintWriter;
import java.io.Writer;
import java.nio.file.Path;
import java.time.InstantSource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.HelpCommand;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ScopeType;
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
      CompletionCommand.class,
      HelpCommand.class
    })
final class HodosCommand implements Callable<Integer> {

  @Option(
      names = "--color",
      scope = ScopeType.INHERIT,
      paramLabel = "<when>",
      description =
          "Colours the output: auto follows the terminal and the variables NO_COLOR, FORCE_COLOR"
              + " and TERM; always and never decide alone. Default: auto.")
  private ColourChoice color = ColourChoice.AUTO;

  @Spec private CommandSpec spec;
  private final InstantSource clock;
  private final Map<String, String> environment;
  private Progress progress;

  HodosCommand(InstantSource clock, Map<String, String> environment) {
    this.clock = clock;
    this.environment = environment;
    this.progress = new Progress(new PrintWriter(Writer.nullWriter()), clock, false);
  }

  static HodosCommand root(CommandSpec spec) {
    return (HodosCommand) spec.root().userObject();
  }

  static List<Path> programsOf(CommandSpec spec) {
    return Arrays.stream(root(spec).environment.getOrDefault("PATH", "").split(File.pathSeparator))
        .filter(folder -> !folder.isEmpty())
        .map(Path::of)
        .toList();
  }

  static InstantSource clockOf(CommandSpec spec) {
    return root(spec).clock;
  }

  ColourChoice color() {
    return color;
  }

  Progress progress() {
    return progress;
  }

  void progress(Progress progress) {
    this.progress = progress;
  }

  @Override
  public Integer call() {
    spec.commandLine().usage(spec.commandLine().getOut());
    return 0;
  }
}
