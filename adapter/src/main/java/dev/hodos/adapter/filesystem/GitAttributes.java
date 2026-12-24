package dev.hodos.adapter.filesystem;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.eclipse.jgit.attributes.AttributesNode;
import org.eclipse.jgit.attributes.AttributesRule;

final class GitAttributes {

  private static final String GENERATED = "linguist-generated";

  private final Map<Path, List<AttributesRule>> rules = new HashMap<>();
  private final Optional<Path> repository;

  GitAttributes(Path root) {
    repository = Repository.around(root.toAbsolutePath().normalize());
  }

  boolean generated(Path file) {
    Path entry = file.toAbsolutePath().normalize();
    return repository.flatMap(top -> generated(top, entry)).orElse(false);
  }

  private Optional<Boolean> generated(Path top, Path entry) {
    for (Path folder = entry.getParent();
        folder != null && folder.startsWith(top);
        folder = folder.getParent()) {
      List<AttributesRule> written = rulesOf(folder);
      String relative = folder.relativize(entry).toString().replace('\\', '/');
      for (AttributesRule rule : written.reversed()) {
        Optional<Boolean> decided =
            rule.isMatch(relative, false) ? decided(rule) : Optional.empty();
        if (decided.isPresent()) {
          return decided;
        }
      }
    }
    return Optional.empty();
  }

  // Linguist reads any value but `false` as generated; git alone would read `=false` as a value.
  private static Optional<Boolean> decided(AttributesRule rule) {
    return rule.getAttributes().stream()
        .filter(attribute -> GENERATED.equals(attribute.getKey()))
        .reduce((_, second) -> second)
        .map(attribute ->
            switch (attribute.getState()) {
              case SET -> true;
              case CUSTOM -> !"false".equals(attribute.getValue());
              case UNSET, UNSPECIFIED -> false;
            });
  }

  private List<AttributesRule> rulesOf(Path folder) {
    return rules.computeIfAbsent(folder, GitAttributes::read);
  }

  private static List<AttributesRule> read(Path folder) {
    Path file = folder.resolve(".gitattributes");
    if (!Files.exists(file)) {
      return List.of();
    }
    try (InputStream in = Files.newInputStream(file)) {
      AttributesNode node = new AttributesNode();
      node.parse(in);
      return node.getRules();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
