package dev.hodos.nav;

import dev.hodos.core.nav.OrgRow;
import dev.hodos.core.nav.RowClass;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * What the generated facts cover of a written specification. A written row is covered when every
 * fact it names is generated; a section is covered when one of its as-is rows is. An intent row
 * leaves the denominator, a to-be row is counted apart: no fact can state it yet, so it is no miss.
 */
public record OrgCoverage(List<OrgRow> rows, Set<String> generated) {

  public OrgCoverage {
    rows = List.copyOf(rows);
    generated = Set.copyOf(generated);
  }

  public String totals() {
    List<OrgRow> asIs = of(RowClass.AS_IS);
    Set<String> sections = asIs.stream().map(OrgRow::section).collect(Collectors.toSet());
    Set<String> covered =
        asIs.stream().filter(this::covered).map(OrgRow::section).collect(Collectors.toSet());
    Set<String> named =
        rows.stream().flatMap(row -> row.facts().stream()).collect(Collectors.toSet());
    long unnamed = generated.stream().filter(fact -> !named.contains(fact)).count();
    return String.format(
        Locale.ROOT,
        """
        sections: %d of %d covered
        as-is: %d of %d rows covered
        to-be: %d rows, counted apart, %d with every fact generated
        intent: %d rows, outside the denominator
        generated facts no written row names: %d of %d
        """,
        covered.size(),
        sections.size(),
        asIs.stream().filter(this::covered).count(),
        asIs.size(),
        of(RowClass.TO_BE).size(),
        of(RowClass.TO_BE).stream().filter(this::covered).count(),
        of(RowClass.INTENT).size(),
        unnamed,
        generated.size());
  }

  public String text() {
    Set<String> missed =
        of(RowClass.AS_IS).stream()
            .filter(row -> !covered(row))
            .map(OrgRow::id)
            .collect(Collectors.toCollection(TreeSet::new));
    return totals()
        + missed.stream().map(id -> "missed: " + id + "\n").collect(Collectors.joining());
  }

  private List<OrgRow> of(RowClass rowClass) {
    return rows.stream().filter(row -> row.rowClass() == rowClass).toList();
  }

  private boolean covered(OrgRow row) {
    return !row.facts().isEmpty() && generated.containsAll(row.facts());
  }
}
