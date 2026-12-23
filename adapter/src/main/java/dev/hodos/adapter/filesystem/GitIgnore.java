package dev.hodos.adapter.filesystem;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.eclipse.jgit.ignore.FastIgnoreRule;
import org.eclipse.jgit.ignore.IgnoreNode;

public final class GitIgnore {

  private final Map<Path, IgnoreNode> rules = new HashMap<>();
  private final Path start;
  private final Optional<Path> repository;

  public GitIgnore(Path root) {
    start = root.toAbsolutePath().normalize();
    repository = repositoryAround(start);
  }

  public boolean ignores(Path path, boolean directory) {
    Path entry = path.toAbsolutePath().normalize();
    return repository.map(top -> matches(top, entry, directory)).orElse(false);
  }

  private boolean matches(Path top, Path entry, boolean directory) {
    for (Path folder = entry.getParent();
        folder != null && folder.startsWith(top);
        folder = folder.getParent()) {
      Boolean ignored = rulesOf(folder).checkIgnored(slashed(folder.relativize(entry)), directory);
      if (ignored != null) {
        return ignored;
      }
    }
    return false;
  }

  private IgnoreNode rulesOf(Path folder) {
    return rules.computeIfAbsent(folder, this::rulesFor);
  }

  // The directory given is read whatever rule matches it: only a rule above it that ignores it,
  // or a directory between, is set aside; every other rule still applies.
  private IgnoreNode rulesFor(Path folder) {
    IgnoreNode node = read(folder);
    if (folder.equals(start) || !start.startsWith(folder)) {
      return node;
    }
    return new IgnoreNode(
        node.getRules().stream().filter(rule -> !ignoresWayDown(rule, folder)).toList());
  }

  private boolean ignoresWayDown(FastIgnoreRule rule, Path folder) {
    for (Path between = start;
        between != null && !between.equals(folder);
        between = between.getParent()) {
      if (rule.getResult() && rule.isMatch(slashed(folder.relativize(between)), true, true)) {
        return true;
      }
    }
    return false;
  }

  private static IgnoreNode read(Path folder) {
    Path file = folder.resolve(".gitignore");
    IgnoreNode node = new IgnoreNode();
    if (Files.exists(file)) {
      try (InputStream in = Files.newInputStream(file)) {
        node.parse(file.toString(), in);
      } catch (IOException e) {
        throw new UncheckedIOException("Cannot read " + file, e);
      }
    }
    return node;
  }

  private static Optional<Path> repositoryAround(Path start) {
    for (Path folder = start; folder != null; folder = folder.getParent()) {
      if (Files.exists(folder.resolve(".git"))) {
        return Optional.of(folder);
      }
    }
    return Optional.empty();
  }

  private static String slashed(Path relative) {
    return relative.toString().replace('\\', '/');
  }
}
