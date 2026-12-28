package dev.hodos.adapter.filesystem;

import dev.hodos.core.tree.Glob;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

public final class TreeFiles {

  private final Path root;
  private final GitIgnore ignore;
  private @Nullable List<Path> files;

  public TreeFiles(Path root) {
    this.root = root;
    this.ignore = new GitIgnore(root);
  }

  public boolean matches(String glob) {
    return walked().stream().anyMatch(new Glob(glob)::matches);
  }

  public SortedMap<String, String> governed(Collection<String> globs) {
    SortedMap<String, String> lists = new TreeMap<>();
    globs.forEach(glob -> {
      Glob matcher = new Glob(glob);
      lists.put(
          "glob:" + glob,
          walked().stream()
              .filter(matcher::matches)
              .map(path -> path.toString().replace('\\', '/'))
              .sorted()
              .collect(Collectors.joining("\n")));
    });
    return lists;
  }

  public SortedMap<String, String> texts(Collection<String> globs) {
    List<Glob> matchers = globs.stream().map(Glob::new).toList();
    SortedMap<String, String> texts = new TreeMap<>();
    walked().stream()
        .filter(path -> matchers.stream().anyMatch(matcher -> matcher.matches(path)))
        .forEach(path -> texts.put(path.toString().replace('\\', '/'), text(root.resolve(path))));
    return texts;
  }

  public SortedMap<String, byte[]> bytes(Collection<String> globs) {
    List<Glob> matchers = globs.stream().map(Glob::new).toList();
    SortedMap<String, byte[]> bytes = new TreeMap<>();
    walked().stream()
        .filter(path -> matchers.stream().anyMatch(matcher -> matcher.matches(path)))
        .forEach(path -> bytes.put(path.toString().replace('\\', '/'), read(root.resolve(path))));
    return bytes;
  }

  private static byte[] read(Path file) {
    try {
      return Files.readAllBytes(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private static String text(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private List<Path> walked() {
    List<Path> read = files;
    if (read == null) {
      read = List.copyOf(walk());
      files = read;
    }
    return read;
  }

  private List<Path> walk() {
    List<Path> found = new ArrayList<>();
    try {
      Files.walkFileTree(
          root,
          new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path folder, BasicFileAttributes attributes) {
              return folder.equals(root) || (kept(folder, true) && !GitPaths.nestedWorktree(folder))
                  ? FileVisitResult.CONTINUE
                  : FileVisitResult.SKIP_SUBTREE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
              if (kept(file, false)) {
                found.add(root.relativize(file));
              }
              return FileVisitResult.CONTINUE;
            }
          });
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the tree under " + root, e);
    }
    return List.copyOf(found);
  }

  private boolean kept(Path path, boolean directory) {
    return !path.getFileName().toString().startsWith(".") && !ignore.ignores(path, directory);
  }
}
