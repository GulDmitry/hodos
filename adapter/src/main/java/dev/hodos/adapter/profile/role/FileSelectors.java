package dev.hodos.adapter.profile.role;

import dev.hodos.adapter.profile.text.Groups;
import dev.hodos.core.profile.FileSelector;
import dev.hodos.core.profile.IgnoreRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Glob;
import dev.hodos.core.tree.Header;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

final class FileSelectors {

  private final List<Selector> selectors;
  private final List<Glob> ignores;

  FileSelectors(Profile profile) {
    selectors = profile.files().stream().map(Selector::new).toList();
    ignores =
        profile.ignores().stream()
            .map(IgnoreRule::glob)
            .flatMap(Optional::stream)
            .map(Glob::new)
            .toList();
  }

  Set<String> idsOf(String file) {
    Path path = Path.of(file);
    return ignores.stream().anyMatch(ignore -> ignore.matches(path))
        ? Set.of()
        : selectors.stream()
            .filter(selector -> selector.glob().matches(path))
            .map(Selector::id)
            .collect(Collectors.toSet());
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

  private record Selector(String id, Glob glob, Optional<String> header) {

    Selector(FileSelector selector) {
      this(selector.id(), new Glob(selector.glob()), selector.header());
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
