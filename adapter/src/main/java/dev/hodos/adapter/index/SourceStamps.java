package dev.hodos.adapter.index;

import dev.hodos.core.digest.Sha256;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.Collection;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * The size, modification time and digest of each source, kept in {@code .hodos/cache/index}. A
 * source is opened only when its size or time differs from its stamp, or when its time is not older
 * than the stamps file's: a change inside one clock tick leaves size and time alone (git's "racy"
 * entry), so such a stamp is never trusted.
 */
public final class SourceStamps {

  private static final TypeReference<SortedMap<String, Stamp>> STAMPS = new TypeReference<>() {};

  private final JsonMapper mapper = IndexJson.mapper();
  private final Path root;
  private final Path file;
  private final boolean cached;

  /** Stamps of the sources under {@code root}, kept under {@code state}. */
  public SourceStamps(Path root, Path state, boolean cached) {
    this.root = root;
    this.file = state.resolve("cache").resolve("index").resolve("stamps.json");
    this.cached = cached;
  }

  /**
   * The digest of each source's text, by path; {@code text} reads a source that must be opened.
   * Cached, only a source whose stamp does not hold is opened.
   */
  public SortedMap<String, String> hashes(Collection<String> paths, Function<String, String> text) {
    SortedMap<String, Stamp> before = cached ? stamps() : new TreeMap<>();
    FileTime written = modified(file).orElse(FileTime.fromMillis(Long.MIN_VALUE));
    SortedMap<String, Stamp> now = new TreeMap<>();
    SortedMap<String, String> hashes = new TreeMap<>();
    boolean opened = false;
    for (String path : paths) {
      Optional<BasicFileAttributes> seen = attributes(root.resolve(path));
      Optional<Stamp> kept =
          seen.flatMap(attributes ->
              Optional.ofNullable(before.get(path))
                  .filter(stamp -> stamp.size() == attributes.size())
                  .filter(stamp -> stamp.modified() == attributes.lastModifiedTime().toMillis())
                  .filter(_ -> attributes.lastModifiedTime().compareTo(written) < 0));
      opened |= kept.isEmpty();
      String hash = kept.map(Stamp::hash).orElseGet(() -> Sha256.of(text.apply(path)));
      hashes.put(path, hash);
      seen.ifPresent(attributes ->
          now.put(
              path, new Stamp(attributes.size(), attributes.lastModifiedTime().toMillis(), hash)));
    }
    if (cached && (opened || !now.keySet().equals(before.keySet()))) {
      CacheFiles.write(file, mapper.writeValueAsString(now) + "\n");
    }
    return hashes;
  }

  private SortedMap<String, Stamp> stamps() {
    if (!Files.isRegularFile(file)) {
      return new TreeMap<>();
    }
    try {
      return mapper.readValue(Files.readString(file), STAMPS);
    } catch (JacksonException _) {
      return new TreeMap<>();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private static Optional<FileTime> modified(Path path) {
    return attributes(path).map(BasicFileAttributes::lastModifiedTime);
  }

  private static Optional<BasicFileAttributes> attributes(Path path) {
    try {
      return Optional.of(Files.readAttributes(path, BasicFileAttributes.class));
    } catch (IOException _) {
      return Optional.empty();
    }
  }

  record Stamp(long size, long modified, String hash) {}
}
