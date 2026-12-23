package dev.hodos.cli;

import dev.hodos.adapter.index.FreshIndex;
import dev.hodos.adapter.index.IndexFile;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.Summary;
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
      return new Indexed(
          configuration,
          index.index(
              assembly.tree(root, assembly.reader(root, configuration)),
              configuration.profile() + "@" + new ManifestVersion().getVersion()[0],
              rebuild));
    } catch (ConfigurationException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  record Indexed(Configuration configuration, Index index) {}
}
