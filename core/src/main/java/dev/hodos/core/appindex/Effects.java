package dev.hodos.core.appindex;

import dev.hodos.core.config.AppIndexSettings;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;

public final class Effects {

  private final List<PathMatcher> outward;
  private final List<PathMatcher> irreversible;

  public Effects(AppIndexSettings settings) {
    outward = matchers(settings.outward());
    irreversible = matchers(settings.irreversible());
  }

  public Effect of(Binding binding, String target) {
    Path named = Path.of(target);
    if (irreversible.stream().anyMatch(glob -> glob.matches(named))) {
      return Effect.IRREVERSIBLE;
    }
    if (outward.stream().anyMatch(glob -> glob.matches(named))) {
      return Effect.OUTWARD;
    }
    if (binding == Binding.ROUTE) {
      return Effect.WRITE;
    }
    String method = target.substring(0, Math.max(0, target.indexOf(' ')));
    return switch (method) {
      case "GET", "HEAD", "OPTIONS" -> Effect.READ;
      case "DELETE" -> Effect.IRREVERSIBLE;
      case null, default -> Effect.WRITE;
    };
  }

  private static List<PathMatcher> matchers(List<String> globs) {
    return globs.stream()
        .map(glob -> FileSystems.getDefault().getPathMatcher("glob:" + glob))
        .toList();
  }
}
