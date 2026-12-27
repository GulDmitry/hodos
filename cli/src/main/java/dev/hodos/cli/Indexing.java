package dev.hodos.cli;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.http.JdkHttp;
import dev.hodos.adapter.index.FreshIndex;
import dev.hodos.adapter.index.IndexFolder;
import dev.hodos.adapter.index.PagedIndex;
import dev.hodos.adapter.index.SegmentsFolder;
import dev.hodos.adapter.index.SourceStamps;
import dev.hodos.adapter.index.SummariesFile;
import dev.hodos.adapter.java.JavaSymbols;
import dev.hodos.adapter.model.ModelDrivers;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.cli.compose.ToolKey;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.digest.Sha256;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexReads;
import dev.hodos.core.index.Reading;
import dev.hodos.core.index.Summaries;
import dev.hodos.core.index.Summary;
import dev.hodos.core.index.Verbs;
import dev.hodos.core.port.Embedder;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.SortedMap;
import java.util.function.Supplier;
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
    return index(root, rebuild, cache, new IndexFolder(root));
  }

  Indexed index(Path root, boolean rebuild, CacheAssembly cache, IndexFolder folder) {
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
    try {
      ConfigurationAssembly assembly = new ConfigurationAssembly();
      Configuration configuration = assembly.configuration(root);
      IndexCompiler compiler = new IndexCompiler(new Summary(configuration.caps().summaryChars()));
      String tool = new ToolKey().value();
      FreshIndex index =
          cache.keeps()
              ? new FreshIndex(folder, new PagedIndex(compiler, new SegmentsFolder(root)), tool)
              : new FreshIndex(folder, compiler, tool);
      DirectoryTree files = assembly.tree(root, assembly.reader(root, configuration));
      JavaSymbols symbols = assembly.symbols(root, configuration, cache.declaredTypes());
      SpecTree tree = assembly.coded(root, configuration, files, symbols);
      SortedMap<String, String> hashes =
          new SourceStamps(root, cache.keeps())
              .hashes(files.paths(), path -> files.text(path).orElseThrow());
      assembly
          .otherSources(root, configuration, files, symbols)
          .forEach((path, text) -> hashes.put(path, Sha256.of(text)));
      IndexMeta now =
          IndexMeta.hashed(
              tool,
              configuration.profile() + "@" + new ManifestVersion().getVersion()[0],
              new Profiles().text(configuration.profile(), root),
              hashes);
      IndexReads reads = index.reads(tree, now, rebuild);
      Supplier<Index> whole = () -> folder.read().orElseThrow();
      Optional<Embedder> embedder =
          new ModelDrivers(System.getenv(), new JdkHttp(), HodosCommand.clockOf(spec))
              .embedder(configuration.nav());
      Summaries summaries =
          new Summaries(new SummariesFile(root, configuration.reach().summaries()).read());
      return new Indexed(
          configuration,
          new Reading(
              tree,
              () ->
                  embedder
                      .map(each -> DenseVectors.of(root, configuration, whole.get(), tree, each))
                      .orElseGet(Dense::off)),
          reads,
          whole,
          summaries);
    } catch (ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  /** {@code whole} reads the index into memory, for the commands that rank or write all of it. */
  record Indexed(
      Configuration configuration,
      Reading reading,
      IndexReads reads,
      Supplier<Index> whole,
      Summaries summaries) {

    Index index() {
      return whole.get();
    }

    SpecTree tree() {
      return reading.tree();
    }

    Verbs verbs() {
      return new Verbs(reads, reading, configuration.caps());
    }
  }
}
