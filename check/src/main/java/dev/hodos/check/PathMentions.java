package dev.hodos.check;

import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Prose;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class PathMentions {

  private static final Pattern PLACEHOLDER = Pattern.compile("<[^<>/\\s]+>");
  private static final String README = "/README.md";
  private static final String UP = "..";
  private static final String HERE = ".";

  Set<String> named(DocumentTree page, Set<String> documents) {
    String folder = page.file().contains("/") ? page.file().replaceFirst("/[^/]*$", "") : "";
    return Prose.of(page)
        .flatMap(List::stream)
        .filter(Code.class::isInstance)
        .map(code -> ((Code) code).text().strip())
        .filter(text -> !text.isEmpty())
        .flatMap(text ->
            Stream.of(folder, "")
                .distinct()
                .map(base ->
                    PLACEHOLDER.matcher(text).find()
                        ? matched(base, text, documents)
                        : resolved(base, text, documents))
                .filter(found -> !found.isEmpty())
                .findFirst()
                .stream())
        .flatMap(Set::stream)
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static Set<String> resolved(String base, String text, Set<String> documents) {
    return normal(base.isEmpty() ? text : base + "/" + text)
        .map(path ->
            Stream.of(path, path.replaceFirst("/?$", README).replaceFirst("^/", ""))
                .filter(documents::contains)
                .findFirst()
                .map(Set::of)
                .orElseGet(() -> text.endsWith("/") ? below(path, documents) : Set.of()))
        .orElse(Set.of());
  }

  private static Set<String> below(String folder, Set<String> documents) {
    String prefix = folder + "/";
    return documents.stream()
        .filter(document -> !folder.isEmpty() && document.startsWith(prefix))
        .collect(Collectors.toSet());
  }

  private static Set<String> matched(String base, String text, Set<String> documents) {
    boolean folderOnly = text.endsWith("/");
    List<String> segments = Arrays.asList(text.replaceFirst("/$", "").split("/", -1));
    List<String> folders = folderOnly ? segments : segments.subList(0, segments.size() - 1);
    boolean placeholderFolder =
        folders.stream().anyMatch(each -> PLACEHOLDER.matcher(each).matches());
    boolean literalFolder = folders.stream().anyMatch(each -> !PLACEHOLDER.matcher(each).find());
    if (!placeholderFolder || !literalFolder) {
      return Set.of();
    }
    String expression =
        segments.stream().map(PathMentions::segment).collect(Collectors.joining("/"))
            + (folderOnly ? "/.+" : "");
    Pattern template =
        Pattern.compile(base.isEmpty() ? expression : Pattern.quote(base) + "/" + expression);
    return documents.stream()
        .filter(document -> template.matcher(document).matches())
        .collect(Collectors.toSet());
  }

  private static String segment(String written) {
    return Arrays.stream(PLACEHOLDER.split(written, -1))
        .map(literal -> literal.isEmpty() ? "" : Pattern.quote(literal))
        .collect(Collectors.joining("[^/]+"));
  }

  private static Optional<String> normal(String path) {
    Deque<String> kept = new ArrayDeque<>();
    for (String segment : path.split("/", -1)) {
      if (UP.equals(segment)) {
        if (kept.isEmpty()) {
          return Optional.empty();
        }
        kept.removeLast();
      } else if (!segment.isEmpty() && !HERE.equals(segment)) {
        kept.addLast(segment);
      }
    }
    return Optional.of(String.join("/", kept));
  }
}
