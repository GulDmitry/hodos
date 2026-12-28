package dev.hodos.cli;

import dev.hodos.adapter.cache.CacheFolder;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.core.cache.NoCache;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;

/** Indexes a tree as a release does, keeping a segment a page, and reads those segments back. */
final class TestCachedIndexBuilder {

  private TestCachedIndexBuilder() {}

  /** The tree's layers: one OpenAPI file the specification does not name. */
  static void layers(Path tree) throws IOException {
    Files.createDirectories(tree.resolve("api"));
    Files.writeString(
        tree.resolve("api/openapi.json"),
        "{\"openapi\": \"3.1.0\", \"paths\": {\"/a\": {\"get\": {}}}}");
    Files.writeString(tree.resolve("hodos.yml"), "layers: {openapi: [api/openapi.json]}\n");
  }

  static void build(Path tree) {
    new Indexing(
            Objects.requireNonNull(Hodos.commandLine().getSubcommands().get("index"))
                .getCommandSpec())
        .index(tree, false, new CacheAssembly(new CacheFolder(tree.resolve(".hodos")), "any-size"));
  }

  /** The same index as one compile of the whole tree, nothing kept. */
  static void buildWhole(Path tree) {
    new Indexing(
            Objects.requireNonNull(Hodos.commandLine().getSubcommands().get("index"))
                .getCommandSpec())
        .index(tree, false, new CacheAssembly(new NoCache(), "any-size"));
  }

  /** Each kept segment's text by file name; the name hashes the page's path. */
  static SortedMap<String, String> segments(Path tree) {
    Path folder = tree.resolve(".hodos/cache/index/segments");
    SortedMap<String, String> kept = new TreeMap<>();
    try (Stream<Path> files = Files.list(folder)) {
      for (Path file : files.filter(each -> each.toString().endsWith(".json")).toList()) {
        kept.put(file.getFileName().toString(), Files.readString(file));
      }
    } catch (IOException e) {
      throw new UncheckedIOException("cannot read the segments of " + tree, e);
    }
    return kept;
  }

  /** The names of the segments that are new or whose text differs in {@code after}. */
  static List<String> compiled(SortedMap<String, String> before, SortedMap<String, String> after) {
    return after.entrySet().stream()
        .filter(each -> !each.getValue().equals(before.get(each.getKey())))
        .map(Map.Entry::getKey)
        .toList();
  }
}
