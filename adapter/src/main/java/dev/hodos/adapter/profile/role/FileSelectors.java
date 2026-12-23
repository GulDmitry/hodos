package dev.hodos.adapter.profile.role;

import dev.hodos.adapter.profile.text.Groups;
import dev.hodos.core.profile.FileSelector;
import dev.hodos.core.profile.IgnoreRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Header;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class FileSelectors {

  private static final String ROOT_OR_BELOW = "**/";

  private final List<Selector> selectors;
  private final List<PathMatcher> ignores;

  FileSelectors(Profile profile) {
    selectors = profile.files().stream().map(Selector::new).toList();
    ignores =
        profile.ignores().stream()
            .map(IgnoreRule::glob)
            .flatMap(Optional::stream)
            .map(FileSelectors::matcher)
            .toList();
  }

  Optional<FileRole> role(DocumentTree tree) {
    Path path = Path.of(tree.file());
    if (ignores.stream().anyMatch(ignore -> ignore.matches(path))) {
      return Optional.empty();
    }
    return selectors.stream()
        .map(selector -> selector.role(path, tree.header()))
        .flatMap(Optional::stream)
        .findFirst();
  }

  private static PathMatcher matcher(String glob) {
    PathMatcher anywhere = FileSystems.getDefault().getPathMatcher("glob:" + glob);
    if (!glob.startsWith(ROOT_OR_BELOW)) {
      return anywhere;
    }
    PathMatcher atRoot =
        FileSystems.getDefault().getPathMatcher("glob:" + glob.substring(ROOT_OR_BELOW.length()));
    return path -> anywhere.matches(path) || atRoot.matches(path);
  }

  private record Selector(String id, PathMatcher glob, Optional<String> header) {

    Selector(FileSelector selector) {
      this(selector.id(), matcher(selector.glob()), selector.header());
    }

    Optional<FileRole> role(Path path, Optional<Header> written) {
      if (!glob.matches(path)) {
        return Optional.empty();
      }
      if (header.isEmpty()) {
        return Optional.of(new FileRole(id, Map.of()));
      }
      return written
          .flatMap(text -> Groups.of(header, text.text()))
          .map(groups -> new FileRole(id, groups));
    }
  }
}
