package dev.hodos.cli;

import dev.hodos.cli.compose.Hosting;
import dev.hodos.cli.compose.Locations;
import dev.hodos.cli.compose.Progress;
import java.io.File;
import java.io.PrintWriter;
import java.io.Writer;
import java.nio.file.Path;
import java.time.InstantSource;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.HelpCommand;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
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

  @Option(
      names = "--config",
      scope = ScopeType.INHERIT,
      paramLabel = "<file>",
      description =
          "Reads the settings from this hodos.yml, not the one at the root of the tree; read by"
              + " check, index, route, search, open, neighbours, export llms-txt, mcp and serve.")
  private Optional<Path> config = Optional.empty();

  @Option(
      names = "--state",
      scope = ScopeType.INHERIT,
      paramLabel = "<folder>",
      description =
          "Keeps the index, the cache and the vectors in this folder, not .hodos of the tree, so"
              + " a read-only tree is read; read by the commands of --config, for one tree; nav"
              + " bench and nav ablate refuse it.")
  private Optional<Path> state = Optional.empty();

  @Spec private CommandSpec spec;
  private final InstantSource clock;
  private final Hosting hosting;

  HodosCommand(InstantSource clock, Map<String, String> environment) {
    this.clock = clock;
    this.hosting =
        new Hosting(
            Arrays.stream(environment.getOrDefault("PATH", "").split(File.pathSeparator))
                .filter(folder -> !folder.isEmpty())
                .map(Path::of)
                .toList(),
            new Progress(discarded(), clock, false));
  }

  private static PrintWriter discarded() {
    return new PrintWriter(Writer.nullWriter());
  }

  static HodosCommand root(CommandSpec spec) {
    return (HodosCommand) spec.root().userObject();
  }

  static Locations locationsOf(CommandSpec spec) {
    HodosCommand root = root(spec);
    return new Locations(root.config, root.state);
  }

  static void refuseState(CommandSpec spec) {
    if (locationsOf(spec).keepsState()) {
      throw new ParameterException(
          spec.commandLine(),
          "`--state` names one folder, and `"
              + spec.name()
              + "` reads several trees: one folder cannot hold several trees");
    }
  }

  static InstantSource clockOf(CommandSpec spec) {
    return root(spec).clock;
  }

  ColourChoice color() {
    return color;
  }

  Hosting hosting() {
    return hosting;
  }

  @Override
  public Integer call() {
    spec.commandLine().usage(spec.commandLine().getOut());
    return 0;
  }
}
