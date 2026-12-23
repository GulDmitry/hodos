package dev.hodos.cli;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.index.FreshIndex;
import dev.hodos.adapter.index.IndexFile;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.Summary;
import dev.hodos.core.profile.ProfileException;
import java.nio.file.Files;
import java.nio.file.Path;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

final class Indexing {

  private final CommandSpec spec;

  Indexing(CommandSpec spec) {
    this.spec = spec;
  }

  Indexed index(Path root, boolean rebuild) {
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
    try {
      ConfigurationAssembly assembly = new ConfigurationAssembly();
      Configuration configuration = assembly.configuration(root);
      FreshIndex index =
          new FreshIndex(
              new IndexFile(root),
              new IndexCompiler(new Summary(configuration.caps().summaryChars())));
      DirectoryTree tree = assembly.tree(root, assembly.reader(root, configuration));
      return new Indexed(
          configuration,
          tree,
          index.index(
              tree,
              configuration.profile() + "@" + new ManifestVersion().getVersion()[0],
              new Profiles().text(configuration.profile(), root),
              rebuild));
    } catch (ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  record Indexed(Configuration configuration, DirectoryTree tree, Index index) {}
}
