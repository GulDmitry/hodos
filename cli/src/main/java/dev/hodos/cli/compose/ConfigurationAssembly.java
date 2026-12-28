package dev.hodos.cli.compose;

import dev.hodos.adapter.config.ConfigurationReader;
import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.filesystem.KeptTree;
import dev.hodos.adapter.filesystem.MountedTree;
import dev.hodos.adapter.java.DeclaredTypes;
import dev.hodos.adapter.java.JavaSymbols;
import dev.hodos.adapter.markdown.MarkdownMutator;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.adapter.treesitter.DeclaredSymbols;
import dev.hodos.adapter.treesitter.TreeSitterQueries;
import dev.hodos.core.code.CodeFacts;
import dev.hodos.core.code.CodeTree;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.layer.LayerTree;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.PagedTree;
import dev.hodos.core.port.SpecTree;
import java.nio.file.Path;
import java.util.List;
import java.util.SortedMap;

public final class ConfigurationAssembly {

  private final Profiles profiles = new Profiles();
  private final ConfigurationReader configuration =
      new ConfigurationReader(profiles, List.copyOf(Gates.descriptions().sequencedKeySet()));

  public Configuration configuration(Path root) {
    return configuration.read(root);
  }

  public Configuration configuration(Path root, Path file) {
    return configuration.read(root, file);
  }

  public Mutator mutator() {
    return new MarkdownMutator();
  }

  public ProfileReader reader(Path root, Configuration read) {
    return profiles.reader(read.profile(), root);
  }

  public DirectoryTree tree(Path root, ProfileReader reader) {
    return new DirectoryTree(root, reader);
  }

  public JavaSymbols symbols(Path root, Configuration read, DeclaredTypes types) {
    return new JavaSymbols(root, read.layers().code().sources(), types);
  }

  public SpecTree coded(Path root, Configuration read, DirectoryTree tree, JavaSymbols symbols) {
    PagedTree code =
        new KeptTree(
            new CodeTree(
                new KeptTree(tree),
                new CodeFacts(
                    new LanguageSymbols(
                        symbols,
                        new DeclaredSymbols(
                            root, read.layers().code().sources(), new TreeSitterQueries())),
                    read.layers().code(),
                    symbols.mentions(tree.codeMentions()))));
    MountedTree mounted = new MountedTree(code, root, read.org());
    return new LayerTree(mounted, DocumentLayers.of(root, read, mounted));
  }

  public SortedMap<String, String> sources(
      Path root, Configuration read, DirectoryTree tree, JavaSymbols symbols) {
    return SourceTexts.of(root, read, tree, symbols);
  }

  public SortedMap<String, String> otherSources(
      Path root, Configuration read, DirectoryTree tree, JavaSymbols symbols) {
    return SourceTexts.others(root, read, tree, symbols);
  }

  public Gates gates(Path root, Configuration read, ProfileReader reader) {
    return new Gates(read, reader, root);
  }
}
