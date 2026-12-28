package dev.hodos.adapter.cache;

import dev.hodos.core.digest.Sha256;
import dev.hodos.core.port.Cache;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Stream;

public final class CacheFolder implements Cache {

  static final String NAME = "[0-9a-f]{64}";
  private static final String TAG =
      """
      Signature: 8a477f597d28d172789f06886806bc55
      # This file is a cache directory tag created by hodos.
      # For information about cache directory tags see https://bford.info/cachedir/
      """;

  private final Path folder;
  private final SortedSet<String> used = new TreeSet<>();

  /**
   * The cache is the {@code cache} folder of {@code state}, the folder of a tree's {@code .hodos}.
   */
  public CacheFolder(Path state) {
    folder = state.resolve("cache");
  }

  @Override
  public Optional<String> read(String key) {
    String name = Sha256.of(key);
    used.add(name);
    try {
      String entry = Files.readString(folder.resolve(name));
      int keyEnd = entry.indexOf('\n');
      int hashEnd = entry.indexOf('\n', keyEnd + 1);
      String payload = entry.substring(hashEnd + 1);
      boolean whole =
          keyEnd >= 0
              && hashEnd > keyEnd
              && entry.substring(0, keyEnd).equals(line(key))
              && entry.substring(keyEnd + 1, hashEnd).equals(Sha256.of(payload));
      return whole ? Optional.of(payload) : Optional.empty();
    } catch (IOException _) {
      return Optional.empty();
    }
  }

  @Override
  public void write(String key, String payload) {
    String name = Sha256.of(key);
    used.add(name);
    try {
      Files.createDirectories(folder);
      writeOnce(".gitignore", "*\n");
      writeOnce("CACHEDIR.TAG", TAG);
      replace(name, line(key) + "\n" + Sha256.of(payload) + "\n" + payload);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + folder.resolve(name), e);
    }
  }

  @Override
  public void finish() {
    if (!Files.isDirectory(folder)) {
      return;
    }
    Optional<Runs> before = Runs.read(folder.resolve("runs"));
    Runs runs = before.map(last -> last.after(used)).orElse(new Runs(used, new TreeSet<>()));
    try {
      replace("runs", runs.text());
      if (before.isPresent()) {
        for (Path entry : entries()) {
          deleteUnless(runs, entry);
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot drop the unused entries of " + folder, e);
    }
  }

  private static void deleteUnless(Runs runs, Path entry) throws IOException {
    if (!runs.names(entry.getFileName().toString())) {
      Files.deleteIfExists(entry);
    }
  }

  private List<Path> entries() throws IOException {
    try (Stream<Path> files = Files.list(folder)) {
      return files.filter(file -> file.getFileName().toString().matches(NAME)).toList();
    }
  }

  private void writeOnce(String name, String text) throws IOException {
    if (!Files.exists(folder.resolve(name))) {
      replace(name, text);
    }
  }

  private void replace(String name, String text) throws IOException {
    Path temporary = Files.createTempFile(folder, ".", ".tmp");
    Files.writeString(temporary, text);
    try {
      Files.move(temporary, folder.resolve(name), StandardCopyOption.ATOMIC_MOVE);
    } catch (AtomicMoveNotSupportedException _) {
      Files.move(temporary, folder.resolve(name), StandardCopyOption.REPLACE_EXISTING);
    }
  }

  private static String line(String key) {
    return key.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r");
  }
}
