package dev.hodos.cli;

import dev.hodos.adapter.mcp.Surface;
import dev.hodos.adapter.mcp.ToolServer;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.Answer;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.Instructions;
import dev.hodos.core.index.Verb;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

final class Serving {

  private final CommandSpec spec;
  private final CacheOptions options;
  private final boolean check;

  Serving(CommandSpec spec, CacheOptions options, boolean check) {
    this.spec = spec;
    this.options = options;
    this.check = check;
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
    CacheAssembly cache = CacheAssembly.of(root, options);
    try {
      Indexing.Indexed indexed = new Indexing(spec).index(root, false, cache);
      Index index = indexed.index();
      String version = new ManifestVersion().getVersion()[0];
      Surface surface =
          new Surface(
              version,
              new Instructions(name).of(index),
              indexed.tree().kinds().stream().map(NodeKind::label).sorted().toList(),
              index.edges().stream().map(edge -> edge.kind().label()).distinct().sorted().toList());
      return new ToolServer(
          (verb, given, continued) -> answer(folder.get(), verb, given, continued),
          surface,
          check ? Optional.of(new McpJudging(spec, folder, options)) : Optional.empty());
    } finally {
      cache.finish();
    }
  }

  private Answer answer(Path root, Verb verb, List<String> given, Optional<String> continued) {
    CacheAssembly cache = CacheAssembly.of(root, options);
    try {
      return new Indexing(spec).index(root, false, cache).verbs().answer(verb, given, continued);
    } catch (ParameterException e) {
      return Answer.refused(String.valueOf(e.getMessage()));
    } finally {
      cache.finish();
    }
  }
}
