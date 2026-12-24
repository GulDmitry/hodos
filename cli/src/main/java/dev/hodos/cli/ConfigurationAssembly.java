package dev.hodos.cli;

import dev.hodos.adapter.config.ConfigurationReader;
import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.adapter.java.JavaSymbols;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.code.CodeFacts;
import dev.hodos.core.code.CodeTree;
import dev.hodos.core.config.Configuration;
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
    return new CodeTree(
        tree, new CodeFacts(new JavaSymbols(root, read.code().sources()), read.code()));
  }

  SortedMap<String, String> sources(Path root, Configuration read, DirectoryTree tree) {
    SortedMap<String, String> sources = new TreeMap<>(tree.sources());
    sources.putAll(new JavaSymbols(root, read.code().sources()).texts());
    sources.putAll(
        new TreeFiles(root)
            .governed(read.code().governs().values().stream().flatMap(List::stream).toList()));
    return sources;
  }

  Gates gates(Path root, Configuration read, ProfileReader reader) {
    return new Gates(read, reader.allowed(), root);
  }
}
