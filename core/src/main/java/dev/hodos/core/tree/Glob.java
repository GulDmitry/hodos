package dev.hodos.core.tree;

import java.nio.file.FileSystems;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.PathMatcher;

public final class Glob {

  private static final String ANY_FOLDER = "**/";

  private final PathMatcher matcher;
  private final PathMatcher atRoot;

  public Glob(String glob) {
    matcher = FileSystems.getDefault().getPathMatcher("glob:" + glob);
    atRoot =
        FileSystems.getDefault()
            .getPathMatcher(
                "glob:"
                    + (glob.startsWith(ANY_FOLDER) ? glob.substring(ANY_FOLDER.length()) : glob));
  }

  public boolean matches(Path path) {
    return matcher.matches(path) || atRoot.matches(path);
  }

  public boolean matches(String path) {
    try {
      return matches(Path.of(path));
    } catch (InvalidPathException _) {
      return false;
    }
  }
}
