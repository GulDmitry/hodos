package dev.hodos.cli;

import dev.hodos.adapter.appindex.AppIndexFolder;
import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.core.appindex.AppIndex;
import dev.hodos.core.appindex.AppIndexCompiler;
import dev.hodos.core.appindex.CardFileCollision;
import dev.hodos.core.appindex.Effects;
import dev.hodos.core.appindex.TaskLines;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "app-index",
    description =
        "Writes the app index: a task line and a card per requirement naming an API operation or"
            + " a UI state, each step with its effect; hodos calls nothing.",
    mixinStandardHelpOptions = true,
    subcommands = AppIndexScoreCommand.class)
final class AppIndexCommand implements Callable<Integer> {

  @Parameters(
      index = "0",
      defaultValue = ".",
      paramLabel = "<directory>",
      description = "The tree to read; the working directory when left out.")
  private Path root = Path.of(".");

  @Option(
      names = "--out",
      paramLabel = "<dir>",
      description = "The folder to write; app-index.path of hodos.yml when left out.")
  private @Nullable Path out;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
    try {
      ConfigurationAssembly assembly = new ConfigurationAssembly();
      Configuration configuration = assembly.configuration(root);
      DirectoryTree files = assembly.tree(root, assembly.reader(root, configuration));
      SpecTree tree =
          assembly.coded(
              root,
              configuration,
              files,
              assembly.symbols(root, configuration, CacheAssembly.off().declaredTypes()));
      if (!tree.kinds().contains(NodeKind.OPERATION) && !tree.kinds().contains(NodeKind.UI_STATE)) {
        spec.commandLine()
            .getErr()
            .printf(
                "no API description and no route inventory was read, so no app index was"
                    + " written\n");
        return 0;
      }
      AppIndex index =
          new AppIndexCompiler(
                  new Effects(
                      configuration.appIndex().outward(), configuration.appIndex().irreversible()))
              .compile(tree.graph());
      Path folder = out != null ? out : root.resolve(configuration.appIndex().path());
      new AppIndexFolder(folder).write(index);
      spec.commandLine().getOut().printf("%s", TaskLines.render(index));
      return 0;
    } catch (ConfigurationException | ProfileException | CardFileCollision e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }
}
