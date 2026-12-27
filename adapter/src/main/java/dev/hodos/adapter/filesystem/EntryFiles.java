package dev.hodos.adapter.filesystem;

import dev.hodos.adapter.markdown.Comments;
import dev.hodos.core.tree.EntryFile;
import dev.hodos.core.tree.Glob;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

/**
 * The files an agent loads that are no page of the tree: dot folders walked, ignored ones left out.
 */
public final class EntryFiles {

  private static final System.Logger LOG = System.getLogger(EntryFiles.class.getName());

  private final List<String> pages = List.of(".md", ".yml", ".yaml");
  private final List<String> marked = List.of(".md", ".mdc");

  private final Path root;
  private final GitPaths git;
  private final Comments comments = new Comments();

  public EntryFiles(Path root) {
    this.root = root;
    this.git = new GitPaths(root);
  }

  public List<EntryFile> read(List<String> globs) {
    List<Glob> matchers = globs.stream().map(Glob::new).toList();
    return walk().stream()
        .filter(path -> matchers.stream().anyMatch(matcher -> matcher.matches(path)))
        .filter(path -> !page(path) && !linkedInside(root.resolve(path)))
        .map(path -> path.toString().replace('\\', '/'))
        .sorted()
        .map(this::entry)
        .flatMap(Optional::stream)
        .toList();
  }

  private Optional<EntryFile> entry(String path) {
    String text;
    try {
      text = Files.readString(root.resolve(path));
    } catch (NoSuchFileException _) {
      return Optional.empty();
    } catch (CharacterCodingException _) {
      LOG.log(System.Logger.Level.WARNING, "hodos: {0} is not UTF-8 text, skipped", path);
      return Optional.empty();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + path, e);
    }
    return Optional.of(
        new EntryFile(
            path,
            text,
            marked.stream().anyMatch(path::endsWith) ? comments.of(path, text) : List.of()));
  }

  private boolean page(Path path) {
    return pages.stream().anyMatch(path.toString()::endsWith)
        && StreamSupport.stream(path.spliterator(), false)
            .noneMatch(part -> part.toString().startsWith("."));
  }

  private boolean linkedInside(Path file) {
    try {
      return Files.isSymbolicLink(file) && file.toRealPath().startsWith(root.toRealPath());
    } catch (NoSuchFileException _) {
      return false;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot resolve the link " + file, e);
    }
  }

  private List<Path> walk() {
    List<Path> found = new ArrayList<>();
    try {
      Files.walkFileTree(
          root,
          new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path folder, BasicFileAttributes attributes) {
              return folder.equals(root)
                      || (!".git".equals(folder.getFileName().toString())
                          && !GitPaths.nestedWorktree(folder)
                          && !git.leavesOut(folder, true))
                  ? FileVisitResult.CONTINUE
                  : FileVisitResult.SKIP_SUBTREE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
              if (!git.leavesOut(file, false)) {
                found.add(root.relativize(file));
              }
              return FileVisitResult.CONTINUE;
            }
          });
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the tree under " + root, e);
    }
    return found;
  }
}
