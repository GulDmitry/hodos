package dev.hodos.core.org.draft;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.org.DraftMarkers;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * A person's acceptance of one drafted requirement: the draft marker goes, and a line naming the
 * cited facts, each by its name without the kind prefix, in code spans takes its place: a layer
 * names a fact by that word, so the requirement {@code specifies} it.
 */
public final class Acceptance {

  private static final String HEADING = "### Requirement:";
  private static final Pattern CITED = Pattern.compile("`([^`]+)`");
  private static final Pattern KIND = Pattern.compile("^#[a-z-]+:");

  private Acceptance() {}

  public static Optional<String> accept(String page, String requirement) {
    List<String> lines = new ArrayList<>(page.lines().toList());
    int heading = heading(lines, requirement);
    if (heading < 0) {
      return Optional.empty();
    }
    int marker = -1;
    List<String> cited = new ArrayList<>();
    for (int at = heading + 1; at < lines.size() && !lines.get(at).startsWith("### "); at++) {
      if (lines.get(at).strip().equals(DraftMarkers.DRAFT)) {
        marker = at;
      }
      if (lines.get(at).startsWith("<!-- " + DraftMarkers.CITES)) {
        CITED.matcher(lines.get(at)).results().forEach(found -> cited.add(named(found.group(1))));
      }
    }
    if (marker < 0) {
      return Optional.empty();
    }
    lines.set(
        marker,
        "Specifies: " + String.join(" ", cited.stream().map(fact -> "`" + fact + "`").toList()));
    return Optional.of(String.join("\n", lines) + "\n");
  }

  private static String named(String fact) {
    return FieldFact.word(new CanonicalId(fact))
        .orElseGet(() -> KIND.matcher(fact).replaceFirst(""));
  }

  private static int heading(List<String> lines, String requirement) {
    for (int at = 0; at < lines.size(); at++) {
      String line = lines.get(at);
      if (line.startsWith(HEADING)
          && line.substring(HEADING.length())
              .strip()
              .toLowerCase(Locale.ROOT)
              .equals(requirement.strip().toLowerCase(Locale.ROOT))) {
        return at;
      }
    }
    return -1;
  }
}
