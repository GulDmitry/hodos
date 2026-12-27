package dev.hodos.rules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

final class SitePage {

  static final String REPOSITORY_BLOB = "https://github.com/GulDmitry/hodos/blob/main/";

  private static final Pattern REFERENCE =
      Pattern.compile("<(\\w+)\\b[^>]*?\\b(?:href|src)=\"([^\"]*)\"");

  private static final Pattern STYLE_LOAD =
      Pattern.compile("@import[^;]*;|url\\(\\s*['\"]?(?:https?:)?//[^)]*\\)");

  private final Path root = Path.of(System.getProperty("hodos.root"));
  private final Path site = root.resolve("site");

  boolean holds(String file) {
    return Files.isRegularFile(site.resolve(file));
  }

  boolean treeHolds(String file) {
    return Files.isRegularFile(root.resolve(file));
  }

  List<String> localLinks() {
    return references().stream()
        .filter(link -> !link.startsWith("http") && !link.startsWith("#"))
        .toList();
  }

  List<String> repositoryLinks() {
    return references().stream()
        .filter(link -> link.startsWith(REPOSITORY_BLOB))
        .map(link -> link.substring(REPOSITORY_BLOB.length()).replaceFirst("#.*", ""))
        .toList();
  }

  List<String> loadedFromAnotherHost() {
    Matcher matcher = REFERENCE.matcher(page());
    List<String> loaded =
        matcher
            .results()
            .filter(match -> !"a".equals(match.group(1)))
            .map(match -> match.group(2))
            .filter(link -> link.startsWith("http") || link.startsWith("//"))
            .toList();
    List<String> styled = STYLE_LOAD.matcher(style()).results().map(MatchResult::group).toList();
    return Stream.concat(loaded.stream(), styled.stream()).toList();
  }

  private List<String> references() {
    return REFERENCE.matcher(page()).results().map(match -> match.group(2)).toList();
  }

  private String style() {
    try {
      return Files.readString(site.resolve("style.css"));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the site style of " + site, e);
    }
  }

  private String page() {
    try {
      return Files.readString(site.resolve("index.html"));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the site page of " + site, e);
    }
  }
}
