package dev.hodos.core.org.draft;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.org.DraftMarkers;
import dev.hodos.core.port.SpecFormat;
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

  private static final Pattern CITED = Pattern.compile("`([^`]+)`");
  private static final Pattern KIND = Pattern.compile("^#[a-z-]+:");

  private final SpecFormat format;

  public Acceptance(SpecFormat format) {
    this.format = format;
  }

  public Optional<String> accept(String page, String requirement) {
    List<String> lines = new ArrayList<>(page.lines().toList());
    Optional<SpecFormat.Requirement> block = find(page, requirement);
    if (block.isEmpty()) {
      return Optional.empty();
    }
    int heading = block.get().line();
    int end = heading + (int) block.get().text().lines().count();
    int marker = -1;
    List<String> cited = new ArrayList<>();
    for (int at = heading + 1; at < end; at++) {
      if (DraftMarkers.DRAFT.equals(lines.get(at).strip())) {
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

  private Optional<SpecFormat.Requirement> find(String page, String requirement) {
    String wanted = requirement.strip().toLowerCase(Locale.ROOT);
    return format.requirements(page).stream()
        .filter(found -> found.name().toLowerCase(Locale.ROOT).equals(wanted))
        .findFirst();
  }
}
