package dev.hodos.check;

import java.util.regex.Pattern;

/** Two requirement bodies where one says SHALL and the other SHALL NOT on the same clause. */
final class ShallRule {

  private static final String SHALL = "SHALL";
  private static final String SHALL_NOT = "SHALL NOT";
  private static final Pattern SENTENCE = Pattern.compile("[.\\n]");

  private ShallRule() {}

  static boolean conflict(String first, String second) {
    return negated(first) != negated(second)
        && affirmed(first)
        && affirmed(second)
        && clause(first).equals(clause(second));
  }

  private static boolean negated(String body) {
    return body.contains(SHALL_NOT);
  }

  private static boolean affirmed(String body) {
    return body.contains(SHALL);
  }

  private static String clause(String body) {
    String after =
        negated(body)
            ? body.substring(body.indexOf(SHALL_NOT) + SHALL_NOT.length())
            : body.substring(body.indexOf(SHALL) + SHALL.length());
    return SENTENCE.split(after, 2)[0].replaceAll("\\s+", " ").strip();
  }
}
