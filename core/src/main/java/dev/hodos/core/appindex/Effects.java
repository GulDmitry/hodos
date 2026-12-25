package dev.hodos.core.appindex;

import dev.hodos.core.config.AppIndexSettings;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.Set;

public final class Effects {

  private static final Set<String> READS = Set.of("GET", "HEAD", "OPTIONS");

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
    if (READS.contains(method)) {
      return Effect.READ;
    }
    return "DELETE".equals(method) ? Effect.IRREVERSIBLE : Effect.WRITE;
  }

  private static List<PathMatcher> matchers(List<String> globs) {
    return globs.stream()
        .map(glob -> FileSystems.getDefault().getPathMatcher("glob:" + glob))
        .toList();
  }
}
