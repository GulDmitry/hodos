package dev.hodos.core.graph;

public final class TermName {

  public static final String NAMESPACE = "term";

  private TermName() {}

  public static String folded(String name) {
    if (name.isEmpty()) {
      return name;
    }
    int first = name.codePointAt(0);
    return Character.toString(Character.toLowerCase(first))
        + name.substring(Character.charCount(first));
  }
}
