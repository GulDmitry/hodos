package dev.hodos.cli.compose;

import dev.hodos.adapter.cache.CacheFolder;
import dev.hodos.adapter.java.DeclaredTypes;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.cache.NoCache;
import dev.hodos.core.cache.RunKey;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.port.Cache;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.SortedMap;

public record CacheAssembly(Cache cache, String toolKey) {

  public static CacheAssembly of(Path root, CacheOptions options) {
    return of(root, Locations.none(), options);
  }

  public static CacheAssembly of(Path root, Locations locations, CacheOptions options) {
    String key = new ToolKey().value();
    return new CacheAssembly(
        options.off() || ToolKey.DEVELOPMENT.equals(key)
            ? new NoCache()
            : new CacheFolder(locations.stateFolder(root)),
        key);
  }

  public static CacheAssembly off() {
    return new CacheAssembly(new NoCache(), ToolKey.DEVELOPMENT);
  }

  /** Whether answers are kept between runs: the stamps and segments of an index are. */
  public boolean keeps() {
    return !(cache instanceof NoCache);
  }

  public DeclaredTypes declaredTypes() {
    return new DeclaredTypes(cache, toolKey);
  }

  public CachedGates gates(
      Path root, Configuration configuration, SortedMap<String, String> sources, String earlier) {
    IndexMeta meta =
        IndexMeta.of(
            toolKey,
            configuration.profile(),
            new Profiles().text(configuration.profile(), root),
            sources);
    return new CachedGates(
        cache, RunKey.of(toolKey, configured(root), meta.hash(), earlier).value());
  }

  public void finish() {
    cache.finish();
  }

  private static String configured(Path root) {
    Path file = root.resolve("hodos.yml");
    try {
      return Files.exists(file) ? Files.readString(file) : "";
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
