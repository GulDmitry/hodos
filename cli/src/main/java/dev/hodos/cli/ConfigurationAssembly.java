package dev.hodos.cli;

import dev.hodos.adapter.appindex.AppIndexFolder;
import dev.hodos.adapter.asyncapi.AsyncApiLayer;
import dev.hodos.adapter.bpmn.ProcessLayer;
import dev.hodos.adapter.config.ConfigurationReader;
import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.filesystem.KeptTree;
import dev.hodos.adapter.filesystem.MountedTree;
import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.adapter.graphql.SdlLayer;
import dev.hodos.adapter.i18n.CatalogLayer;
import dev.hodos.adapter.i18n.RouteInventory;
import dev.hodos.adapter.java.DeclaredTypes;
import dev.hodos.adapter.java.EntityLayer;
import dev.hodos.adapter.java.JavaSymbols;
import dev.hodos.adapter.markdown.MarkdownMutator;
import dev.hodos.adapter.openapi.OpenApiLayer;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.adapter.proto.ProtoLayer;
import dev.hodos.adapter.sql.SqlLayer;
import dev.hodos.adapter.structurizr.OrganizationLayer;
import dev.hodos.adapter.treesitter.DeclaredSymbols;
import dev.hodos.adapter.treesitter.TreeSitterQueries;
import dev.hodos.core.code.CodeFacts;
import dev.hodos.core.code.CodeTree;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.SourceCode;
import dev.hodos.core.layer.LayerTree;
import dev.hodos.core.port.LayerSource;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;

final class ConfigurationAssembly {

  private final Profiles profiles = new Profiles();
  private final ConfigurationReader configuration =
      new ConfigurationReader(profiles, List.copyOf(Gates.descriptions().sequencedKeySet()));

  Configuration configuration(Path root) {
    return configuration.read(root);
  }

  Mutator mutator() {
    return new MarkdownMutator();
  }

  ProfileReader reader(Path root, Configuration read) {
    return profiles.reader(read.profile(), root);
  }

  DirectoryTree tree(Path root, ProfileReader reader) {
    return new DirectoryTree(root, reader);
  }

  JavaSymbols symbols(Path root, Configuration read, DeclaredTypes types) {
    return new JavaSymbols(root, read.layers().code().sources(), types);
  }

  SpecTree coded(Path root, Configuration read, DirectoryTree tree, JavaSymbols symbols) {
    SpecTree code =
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
    TreeFiles files = new TreeFiles(root);
    MountedTree mounted = new MountedTree(code, root, read.org());
    List<LayerSource> layers = new ArrayList<>(CodeFactLayers.of(mounted));
    layers.addAll(
        List.of(
            new OpenApiLayer(files.texts(read.layers().contracts().openapi())),
            new SqlLayer(files.texts(read.layers().contracts().migrations())),
            new EntityLayer(files.texts(read.layers().contracts().entities())),
            new AsyncApiLayer(files.texts(read.layers().contracts().asyncapi())),
            new ProtoLayer(files.bytes(read.layers().contracts().proto())),
            new SdlLayer(files.texts(read.layers().models().graphql())),
            new ProcessLayer(files.texts(read.layers().models().processes())),
            new CatalogLayer(
                files.texts(read.layers().copy().catalogs()), read.layers().copy().concepts()),
            new RouteInventory(files.texts(read.layers().copy().routes())),
            OrganizationLayer.of(root, read.org(), mounted.mounted())));
    return new LayerTree(mounted, layers);
  }

  SortedMap<String, String> sources(
      Path root, Configuration read, DirectoryTree tree, JavaSymbols symbols) {
    SortedMap<String, String> sources = new TreeMap<>(tree.sources());
    SourceCode code = read.layers().code();
    TreeFiles files = new TreeFiles(root);
    sources.putAll(symbols.texts());
    if (!read.org().mounts().isEmpty()) {
      sources.putAll(new MountedTree(tree, root, read.org()).texts(CodeFactLayers.extensions()));
    }
    sources.putAll(files.governed(code.governs().values().stream().flatMap(List::stream).toList()));
    sources.putAll(files.texts(read.layers().contracts().openapi()));
    sources.putAll(files.texts(read.layers().contracts().migrations()));
    sources.putAll(files.texts(read.layers().contracts().entities()));
    sources.putAll(files.texts(read.layers().contracts().asyncapi()));
    sources.putAll(files.texts(read.layers().models().graphql()));
    sources.putAll(files.texts(read.layers().models().processes()));
    sources.putAll(files.texts(read.layers().copy().catalogs()));
    sources.putAll(files.texts(read.layers().copy().routes()));
    sources.putAll(files.texts(read.layers().rules()));
    sources.putAll(files.texts(List.of("hodos-stamps.json")));
    sources.putAll(files.texts(List.of(read.appIndex().path() + "/" + AppIndexFolder.JSON)));
    read.org().model().ifPresent(model -> sources.putAll(files.texts(List.of(model))));
    files
        .bytes(
            Stream.concat(
                    read.layers().contracts().proto().stream(),
                    read.layers().models().scip().stream())
                .toList())
        .forEach((path, bytes) -> sources.put(path, Base64.getEncoder().encodeToString(bytes)));
    code.sources().stream()
        .filter(folder -> Files.isDirectory(root.resolve(folder)))
        .forEach(folder -> sources.put(folder + "/", ""));
    return sources;
  }

  Gates gates(Path root, Configuration read, ProfileReader reader) {
    return new Gates(read, reader, root);
  }
}
