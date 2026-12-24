package dev.hodos.nav.ablate;

import dev.hodos.core.port.Mutator;
import dev.hodos.core.tree.DocumentTree;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class FakeMutator implements Mutator {

  @Override
  public Optional<String> relink(String line, String reference, String destination) {
    return replaced(line, "\\]\\(" + Pattern.quote(reference) + "\\)", "](" + destination + ")");
  }

  @Override
  public Optional<String> retext(String line, String reference, String text) {
    return replaced(
        line,
        "\\[[^\\]]*\\]\\(" + Pattern.quote(reference) + "\\)",
        "[" + text + "](" + reference + ")");
  }

  @Override
  public Optional<String> unlink(String line, String reference) {
    return replaced(line, "\\[([^\\]]*)\\]\\(" + Pattern.quote(reference) + "\\)", "$1");
  }

  @Override
  public Optional<String> retitle(String line, String title, String now) {
    return replaced(line, Pattern.quote(title), Matcher.quoteReplacement(now));
  }

  @Override
  public String page(String title, String reference) {
    return "# " + title + "\n\n[" + title + "](" + reference + ")\n";
  }

  @Override
  public Optional<DocumentTree> document(String path, String text) {
    return Optional.empty();
  }

  private static Optional<String> replaced(String line, String pattern, String replacement) {
    Matcher matcher = Pattern.compile(pattern).matcher(line);
    return matcher.find() ? Optional.of(matcher.replaceFirst(replacement)) : Optional.empty();
  }
}
