package dev.hodos.cli;

import dev.hodos.adapter.appindex.AppIndexFolder;
import dev.hodos.adapter.mcp.OptIns;
import dev.hodos.adapter.mcp.Surface;
import dev.hodos.adapter.mcp.ToolServer;
import dev.hodos.cli.compose.AppIndexTasks;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.CacheOptions;
import dev.hodos.cli.compose.HostedCommand;
import dev.hodos.cli.compose.McpJudging;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.Instructions;
import dev.hodos.core.index.Verb;
import dev.hodos.core.page.Answer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

final class Serving {

  private final CommandSpec spec;
  private final CacheOptions options;
  private final Switched switched;

  Serving(CommandSpec spec, CacheOptions options, Switched switched) {
    this.spec = spec;
    this.options = options;
    this.switched = switched;
  }

  static String named(String location) {
    String trimmed = location.replaceFirst("/+$", "");
    if (trimmed.contains("://")) {
      return trimmed.substring(trimmed.lastIndexOf('/') + 1).replaceFirst("\\.git$", "");
    }
    Path folder = Path.of(location).toAbsolutePath().normalize().getFileName();
    return folder == null ? "tree" : folder.toString();
  }

  // The folder is asked again on every call: a refreshed git source moves it.
  ToolServer server(Supplier<Path> folder, String name) {
    Path root = folder.get();
    CacheAssembly cache = CacheAssembly.of(root, HodosCommand.locationsOf(spec), options);
    try {
      Indexing.Indexed indexed = new Indexing(spec).index(root, false, cache);
      String version = new ManifestVersion().getVersion()[0];
      Surface surface =
          new Surface(
              version,
              new Instructions(name).of(indexed.reads()),
              indexed.tree().kinds().stream().map(NodeKind::label).sorted().toList(),
              Arrays.stream(EdgeKind.values()).map(EdgeKind::label).sorted().toList());
      String stored = indexed.configuration().appIndex().path();
      if (switched.appIndex()
          && !Files.isRegularFile(root.resolve(stored).resolve(AppIndexFolder.JSON))) {
        throw new ParameterException(
            spec.commandLine(),
            "No app index is stored at "
                + stored
                + "/"
                + AppIndexFolder.JSON
                + " of "
                + name
                + ": run hodos app-index first");
      }
      return new ToolServer(
          (verb, given, continued, pageTokens) ->
              answer(folder.get(), verb, given, continued, pageTokens),
          surface,
          new OptIns(
              switched.check()
                  ? Optional.of(
                      new McpJudging(
                          new HostedCommand(spec, HodosCommand.root(spec).hosting()),
                          folder,
                          options))
                  : Optional.empty(),
              switched.appIndex()
                  ? Optional.of(
                      new AppIndexTasks(
                          () -> folder.get().resolve(stored),
                          indexed.configuration().caps().tokens().index()))
                  : Optional.empty()));
    } finally {
      cache.finish();
    }
  }

  private Answer answer(
      Path root,
      Verb verb,
      List<String> given,
      Optional<String> continued,
      Optional<Integer> pageTokens) {
    CacheAssembly cache = CacheAssembly.of(root, HodosCommand.locationsOf(spec), options);
    try {
      return new Indexing(spec)
          .index(root, false, cache)
          .verbs()
          .answer(verb, given, continued, pageTokens);
    } catch (ParameterException e) {
      return Answer.refused(String.valueOf(e.getMessage()));
    } finally {
      cache.finish();
    }
  }

  record Switched(boolean check, boolean appIndex) {}
}
