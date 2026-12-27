package dev.hodos.adapter.index;

import dev.hodos.core.digest.Sha256;
import dev.hodos.core.graph.PageDeclarations;
import dev.hodos.core.index.Segment;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * The compiled segment of each page, kept in {@code .hodos/cache/index/segments}, one file a page
 * under the tool, the profile and the path. Nothing here is in the index: a segment only saves the
 * reading, resolving and compiling of a page that did not change.
 */
public final class SegmentsFolder {

  private final JsonMapper mapper = IndexJson.mapper();
  private final Path folder;

  public SegmentsFolder(Path root) {
    folder = root.resolve(".hodos").resolve("cache").resolve("index").resolve("segments");
  }

  public Optional<Kept> read(String tool, String profileHash, String path) {
    Path file = file(tool, profileHash, path);
    if (!Files.isRegularFile(file)) {
      return Optional.empty();
    }
    try {
      return Optional.of(mapper.readValue(Files.readString(file), Kept.class));
    } catch (JacksonException _) {
      return Optional.empty();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  public void write(String tool, String profileHash, String path, Kept kept) {
    CacheFiles.write(file(tool, profileHash, path), mapper.writeValueAsString(kept) + "\n");
  }

  /** Drops the segment of every page not in {@code paths}, and any of another tool or profile. */
  public void retain(String tool, String profileHash, Collection<String> paths) {
    if (!Files.isDirectory(folder)) {
      return;
    }
    Set<String> keep =
        paths.stream()
            .map(path -> file(tool, profileHash, path).getFileName().toString())
            .collect(Collectors.toSet());
    try (Stream<Path> kept = Files.list(folder)) {
      for (Path each :
          kept.filter(file -> file.getFileName().toString().endsWith(".json")).toList()) {
        if (!keep.contains(each.getFileName().toString())) {
          Files.deleteIfExists(each);
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot drop the stale segments of " + folder, e);
    }
  }

  private Path file(String tool, String profileHash, String path) {
    return folder.resolve(Sha256.of(tool + "\n" + profileHash + "\n" + path) + ".json");
  }

  /**
   * One page's kept compile: the digest of the text and of the tree's context it was made from,
   * what it declares, the digest of every answer of the lookup it resolved against, and the
   * segment.
   */
  public record Kept(
      String text,
      String context,
      PageDeclarations declared,
      SortedMap<String, String> asked,
      Segment segment) {}
}
