package dev.hodos.buildtools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

public final class ClassesDigest {

  private ClassesDigest() {}

  public static void main(String[] args) {
    List<Path> paths = Arrays.stream(args).skip(1).map(Path::of).toList();
    String digest =
        of(
            paths.stream().filter(Files::isDirectory).toList(),
            paths.stream().filter(Files::isRegularFile).toList());
    Path out = Path.of(args[0]);
    try {
      Files.createDirectories(out.toAbsolutePath().getParent());
      Files.writeString(out, digest);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + out, e);
    }
  }

  static String of(List<Path> folders, List<Path> jars) {
    MessageDigest digest = sha256();
    List<Entry> entries = new ArrayList<>();
    folders.forEach(folder -> entries.addAll(entries(folder)));
    entries.sort(Comparator.comparing(Entry::path));
    for (Entry entry : entries) {
      byte[] bytes = read(entry.file());
      digest.update(text(entry.path()));
      digest.update(text(String.valueOf(bytes.length)));
      digest.update(bytes);
    }
    jars.stream()
        .map(jar -> String.valueOf(jar.getFileName()))
        .sorted()
        .forEach(name -> digest.update(text(name)));
    return HexFormat.of().formatHex(digest.digest());
  }

  private static List<Entry> entries(Path folder) {
    try (Stream<Path> files = Files.walk(folder)) {
      return files
          .filter(Files::isRegularFile)
          .map(file -> new Entry(folder.relativize(file).toString().replace('\\', '/'), file))
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + folder, e);
    }
  }

  private static byte[] text(String name) {
    return (name + "\0").getBytes(StandardCharsets.UTF_8);
  }

  private static byte[] read(Path file) {
    try {
      return Files.readAllBytes(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private static MessageDigest sha256() {
    try {
      return MessageDigest.getInstance("SHA-256");
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("No SHA-256 on this Java platform", e);
    }
  }

  private record Entry(String path, Path file) {}
}
