package dev.hodos.cli;

import dev.hodos.adapter.config.ConfigurationReader;
import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.adapter.java.JavaSymbols;
import dev.hodos.adapter.openapi.OpenApiLayer;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.code.CodeFacts;
import dev.hodos.core.code.CodeTree;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.SourceCode;
import dev.hodos.core.layer.LayerTree;
import dev.hodos.core.port.SpecTree;
import java.nio.file.Path;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

final class ConfigurationAssembly {

  private final Profiles profiles = new Profiles();
  private final ConfigurationReader configuration =
      new ConfigurationReader(profiles, List.copyOf(Gates.descriptions().sequencedKeySet()));

  Configuration configuration(Path root) {
    return configuration.read(root);
  }

  ProfileReader reader(Path root, Configuration read) {
    return profiles.reader(read.profile(), root);
  }

  DirectoryTree tree(Path root, ProfileReader reader) {
    return new DirectoryTree(root, reader);
  }

  SpecTree coded(Path root, Configuration read, DirectoryTree tree) {
    SourceCode code = read.layers().code();
    return new LayerTree(
        new CodeTree(tree, new CodeFacts(new JavaSymbols(root, code.sources()), code)),
        List.of(new OpenApiLayer(new TreeFiles(root).texts(read.layers().openapi()))));
  }

  SortedMap<String, String> sources(Path root, Configuration read, DirectoryTree tree) {
    SortedMap<String, String> sources = new TreeMap<>(tree.sources());
    SourceCode code = read.layers().code();
    TreeFiles files = new TreeFiles(root);
    sources.putAll(new JavaSymbols(root, code.sources()).texts());
    sources.putAll(files.governed(code.governs().values().stream().flatMap(List::stream).toList()));
    sources.putAll(files.texts(read.layers().openapi()));
    return sources;
  }

  Gates gates(Path root, Configuration read, ProfileReader reader) {
    return new Gates(read, reader.allowed(), root);
  }
}
