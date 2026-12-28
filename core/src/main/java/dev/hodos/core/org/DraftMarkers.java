package dev.hodos.core.org;

/**
 * The two comments a drafted requirement carries: the draft marker until a person accepts it, and
 * the list of fact ids it cites for good.
 */
public final class DraftMarkers {

  public static final String DRAFT = "<!-- hodos:draft -->";
  public static final String CITES = "hodos:cites";

  private DraftMarkers() {}

  public static String cites(Iterable<String> facts) {
    StringBuilder comment = new StringBuilder("<!-- " + CITES);
    facts.forEach(fact -> comment.append(" `").append(fact).append('`'));
    return comment.append(" -->").toString();
  }
}
