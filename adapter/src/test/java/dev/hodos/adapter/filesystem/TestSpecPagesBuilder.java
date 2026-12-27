package dev.hodos.adapter.filesystem;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Instant;
import java.util.Comparator;
import java.util.UUID;
import java.util.stream.Stream;

/** Writes spec pages under a root, for a test that needs a tree of them on disk. */
public final class TestSpecPagesBuilder implements AutoCloseable {

  private final Path root;

  public TestSpecPagesBuilder(Path root) {
    this.root = root;
  }

  /** A builder over a folder of its own, deleted when the builder closes. */
  public static TestSpecPagesBuilder temporary() {
    try {
      return new TestSpecPagesBuilder(
          Files.createDirectories(
              Path.of(System.getProperty("java.io.tmpdir")).resolve("hodos-" + UUID.randomUUID())));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot create a folder", e);
    }
  }

  public Path root() {
    return root;
  }

  public TestSpecPagesBuilder remove(String path) {
    try {
      Files.deleteIfExists(root.resolve(path));
      return this;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot remove " + path, e);
    }
  }

  @Override
  public void close() {
    try (Stream<Path> files = Files.walk(root)) {
      for (Path file : files.sorted(Comparator.reverseOrder()).toList()) {
        Files.deleteIfExists(file);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot delete " + root, e);
    }
  }

  public TestSpecPagesBuilder page(String path, String text) {
    try {
      Path file = root.resolve(path);
      Files.createDirectories(file.getParent());
      Files.writeString(file, text);
      return this;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + path, e);
    }
  }

  /** A capability spec of {@code count} pages named {@code part1} on, each linking part1. */
  public TestSpecPagesBuilder parts(int count) {
    for (int at = 1; at <= count; at++) {
      page(
          "specs/part" + at + "/spec.md",
          "# part" + at + " Specification\n\nSee [part1](../part1/spec.md).\n");
    }
    return this;
  }

  /** Makes one page unreadable: opening it fails, looking at it does not. */
  public TestSpecPagesBuilder unreadable(String path) {
    try {
      Files.setPosixFilePermissions(
          root.resolve(path), PosixFilePermissions.fromString("---------"));
      return this;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot lock " + path, e);
    }
  }

  /** Makes every page but {@code kept} unreadable: opening one fails, looking at it does not. */
  public TestSpecPagesBuilder unreadableBut(String kept) {
    try (Stream<Path> files = Files.walk(root)) {
      for (Path file : files.filter(Files::isRegularFile).toList()) {
        if (!file.equals(root.resolve(kept))) {
          Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("---------"));
        }
      }
      return this;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot lock the pages of " + root, e);
    }
  }

  public TestSpecPagesBuilder modified(String path, Instant time) {
    try {
      Files.setLastModifiedTime(root.resolve(path), FileTime.from(time));
      return this;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot date " + path, e);
    }
  }
}
