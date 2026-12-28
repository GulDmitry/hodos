package dev.hodos.cli.compose;

import dev.hodos.adapter.appindex.AppIndexFolder;
import dev.hodos.adapter.asyncapi.AsyncApiLayer;
import dev.hodos.adapter.bpmn.ProcessLayer;
import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.filesystem.MountedTree;
import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.adapter.graphql.SdlLayer;
import dev.hodos.adapter.i18n.CatalogLayer;
import dev.hodos.adapter.i18n.RouteInventory;
import dev.hodos.adapter.java.EntityLayer;
import dev.hodos.adapter.java.JavaSymbols;
import dev.hodos.adapter.openapi.OpenApiLayer;
import dev.hodos.adapter.proto.ProtoLayer;
import dev.hodos.adapter.scip.ScipIndex;
import dev.hodos.adapter.sql.SqlLayer;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.SourceCode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;

final class SourceTexts {

  private SourceTexts() {}

  static SortedMap<String, String> of(
      Path root, Configuration read, DirectoryTree tree, JavaSymbols symbols) {
    SortedMap<String, String> sources = new TreeMap<>(tree.sources());
    sources.putAll(others(root, read, tree, symbols));
    return sources;
  }

  /** The sources that are no page of the tree: its pages are named by their stamps instead. */
  static SortedMap<String, String> others(
      Path root, Configuration read, DirectoryTree tree, JavaSymbols symbols) {
    SortedMap<String, String> sources = new TreeMap<>();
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
}
