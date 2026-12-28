package dev.hodos.cli;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.adapter.openspec.OpenSpecFormat;
import dev.hodos.adapter.org.OrgFolder;
import dev.hodos.adapter.org.ScipInputs;
import dev.hodos.adapter.scip.ScipIndex;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.cli.compose.Gates;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.OrgSettings;
import dev.hodos.core.org.render.Generated;
import dev.hodos.core.org.render.Limits;
import dev.hodos.core.org.render.OrgPages;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "generate",
    description =
        "Writes one store a bounded context and a system from the facts of the code and the"
            + " architecture model: fact pages and OpenSpec skeletons, no requirement text.",
    mixinStandardHelpOptions = true)
final class OrgGenerateCommand implements Callable<Integer> {

  @Parameters(
      index = "0",
      defaultValue = ".",
      paramLabel = "<directory>",
      description = "The organization tree to read; the working directory when left out.")
  private Path root = Path.of(".");

  @Option(
      names = "--out",
      paramLabel = "<dir>",
      description = "The folder to write; org.out of hodos.yml when left out.")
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
      OrgSettings org = configuration.org();
      if (org.model().isEmpty() && org.mounts().isEmpty()) {
        spec.commandLine()
            .getErr()
            .printf(
                "no architecture model and no mounted repository is configured (org.model,"
                    + " org.mounts), so nothing was written\n");
        return 0;
      }
      DirectoryTree files = assembly.tree(root, assembly.reader(root, configuration));
      SpecTree tree =
          assembly.coded(
              root,
              configuration,
              files,
              assembly.symbols(root, configuration, CacheAssembly.off().declaredTypes()));
      List<ScipIndex.Input> indexes =
          ScipInputs.of(
              new TreeFiles(root).bytes(configuration.layers().globs(ScipIndex.ID)), org.mounts());
      Generated generated =
          new OrgPages(Limits.of(configuration), new OpenSpecFormat())
              .generate(tree.graph(), ScipIndex.references(indexes));
      ScipIndex.notices(indexes)
          .forEach(notice -> spec.commandLine().getErr().printf("%s\n", notice));
      Path folder = out != null ? out : root.resolve(org.out().orElse(Gates.DEFAULT_ORG_OUT));
      OrgFolder.Written written = new OrgFolder(folder).write(generated.pages());
      generated.notices().forEach(notice -> spec.commandLine().getErr().printf("%s\n", notice));
      spec.commandLine()
          .getOut()
          .printf(
              "%d pages written, %d left because a person wrote them, %d removed\n",
              written.written().size(), written.kept().size(), written.removed().size());
      return 0;
    } catch (ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }
}
