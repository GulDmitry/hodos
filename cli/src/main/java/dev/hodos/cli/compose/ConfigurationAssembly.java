package dev.hodos.cli.compose;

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
import dev.hodos.adapter.scip.ScipIndex;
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

public final class ConfigurationAssembly {

  private final Profiles profiles = new Profiles();
  private final ConfigurationReader configuration =
      new ConfigurationReader(profiles, List.copyOf(Gates.descriptions().sequencedKeySet()));

  public Configuration configuration(Path root) {
    return configuration.read(root);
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
            new OpenApiLayer(files.texts(read.layers().globs(OpenApiLayer.ID))),
            new SqlLayer(files.texts(read.layers().globs(SqlLayer.ID))),
            new EntityLayer(files.texts(read.layers().globs(EntityLayer.ID))),
            new AsyncApiLayer(files.texts(read.layers().globs(AsyncApiLayer.ID))),
            new ProtoLayer(files.bytes(read.layers().globs(ProtoLayer.ID))),
            new SdlLayer(files.texts(read.layers().globs(SdlLayer.ID))),
            new ProcessLayer(files.texts(read.layers().globs(ProcessLayer.ID))),
            new CatalogLayer(
                files.texts(read.layers().globs(CatalogLayer.ID)), read.layers().concepts()),
            new RouteInventory(files.texts(read.layers().globs(RouteInventory.ID))),
            OrganizationLayer.of(root, read.org(), mounted.mounted())));
    return new LayerTree(mounted, layers);
  }

  public SortedMap<String, String> sources(
      Path root, Configuration read, DirectoryTree tree, JavaSymbols symbols) {
    SortedMap<String, String> sources = new TreeMap<>(tree.sources());
    SourceCode code = read.layers().code();
    TreeFiles files = new TreeFiles(root);
    sources.putAll(symbols.texts());
    if (!read.org().mounts().isEmpty()) {
      sources.putAll(new MountedTree(tree, root, read.org()).texts(CodeFactLayers.extensions()));
    }
    sources.putAll(files.governed(code.governs().values().stream().flatMap(List::stream).toList()));
    sources.putAll(files.texts(read.layers().globs(OpenApiLayer.ID)));
    sources.putAll(files.texts(read.layers().globs(SqlLayer.ID)));
    sources.putAll(files.texts(read.layers().globs(EntityLayer.ID)));
    sources.putAll(files.texts(read.layers().globs(AsyncApiLayer.ID)));
    sources.putAll(files.texts(read.layers().globs(SdlLayer.ID)));
    sources.putAll(files.texts(read.layers().globs(ProcessLayer.ID)));
    sources.putAll(files.texts(read.layers().globs(CatalogLayer.ID)));
    sources.putAll(files.texts(read.layers().globs(RouteInventory.ID)));
    sources.putAll(files.texts(read.layers().rules()));
    sources.putAll(files.texts(List.of("hodos-stamps.json")));
    sources.putAll(files.texts(List.of(read.appIndex().path() + "/" + AppIndexFolder.JSON)));
    read.org().model().ifPresent(model -> sources.putAll(files.texts(List.of(model))));
    files
        .bytes(
            Stream.concat(
                    read.layers().globs(ProtoLayer.ID).stream(),
                    read.layers().globs(ScipIndex.ID).stream())
                .toList())
        .forEach((path, bytes) -> sources.put(path, Base64.getEncoder().encodeToString(bytes)));
    code.sources().stream()
        .filter(folder -> Files.isDirectory(root.resolve(folder)))
        .forEach(folder -> sources.put(folder + "/", ""));
    return sources;
  }

  public Gates gates(Path root, Configuration read, ProfileReader reader) {
    return new Gates(read, reader, root);
  }
}
