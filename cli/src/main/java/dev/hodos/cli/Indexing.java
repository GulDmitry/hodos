package dev.hodos.cli;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.http.JdkHttp;
import dev.hodos.adapter.index.FreshIndex;
import dev.hodos.adapter.index.IndexFile;
import dev.hodos.adapter.index.SummariesFile;
import dev.hodos.adapter.index.VectorsFile;
import dev.hodos.adapter.java.JavaSymbols;
import dev.hodos.adapter.model.ModelDrivers;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.Open;
import dev.hodos.core.index.Reading;
import dev.hodos.core.index.Summaries;
import dev.hodos.core.index.Summary;
import dev.hodos.core.index.Vectors;
import dev.hodos.core.index.Verbs;
import dev.hodos.core.port.Embedder;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.InstantSource;
import java.util.Optional;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

final class Indexing {

  private final CommandSpec spec;

  Indexing(CommandSpec spec) {
    this.spec = spec;
  }

  Indexed index(Path root, boolean rebuild) {
    return index(root, rebuild, CacheAssembly.off());
  }

  Indexed index(Path root, boolean rebuild, CacheAssembly cache) {
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
    try {
      ConfigurationAssembly assembly = new ConfigurationAssembly();
      Configuration configuration = assembly.configuration(root);
      FreshIndex index =
          new FreshIndex(
              new IndexFile(root),
              new IndexCompiler(new Summary(configuration.caps().summaryChars())),
              new ToolKey().value());
      DirectoryTree files = assembly.tree(root, assembly.reader(root, configuration));
      JavaSymbols symbols = assembly.symbols(root, configuration, cache.declaredTypes());
      SpecTree tree = assembly.coded(root, configuration, files, symbols);
      Index compiled =
          index.index(
              tree,
              assembly.sources(root, configuration, files, symbols),
              configuration.profile() + "@" + new ManifestVersion().getVersion()[0],
              new Profiles().text(configuration.profile(), root),
              rebuild);
      Optional<Embedder> embedder =
          new ModelDrivers(System.getenv(), new JdkHttp(), InstantSource.system())
              .embedder(configuration.nav());
      Summaries summaries =
          new Summaries(new SummariesFile(root, configuration.reach().summaries()).read());
      return new Indexed(
          configuration,
          new Reading(
              tree,
              () ->
                  embedder
                      .map(each -> dense(new Ranked(root, configuration, compiled, tree), each))
                      .orElseGet(Dense::off)),
          summaries.expanded(summaries.served(compiled, tree), tree),
          summaries,
          compiled);
    } catch (ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  private static Dense dense(Ranked ranked, Embedder embedder) {
    VectorsFile file = new VectorsFile(ranked.root());
    Vectors stored = file.read();
    Vectors now =
        stored.refreshed(
            ranked.configuration().nav().embedding().orElseThrow().name(),
            new Open(ranked.tree()).texts(ranked.index()),
            embedder);
    if (!now.equals(stored)) {
      file.write(now);
    }
    return new Dense(now, embedder, ranked.configuration().caps().denseNodes());
  }

  private record Ranked(Path root, Configuration configuration, Index index, SpecTree tree) {}

  record Indexed(
      Configuration configuration,
      Reading reading,
      Index index,
      Summaries summaries,
      Index extracted) {

    SpecTree tree() {
      return reading.tree();
    }

    Verbs verbs() {
      return new Verbs(index, reading, configuration.caps());
    }
  }
}
