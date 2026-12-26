package dev.hodos.core.index;

import java.util.regex.Pattern;

public final class ConcernRule {

  private static final Pattern UI =
      words(
          "screens?|pages?|buttons?|forms?|dialogs?|modals?|click(?:s|ed)?|display(?:s|ed)?|"
              + "render(?:s|ed)?|layout|colou?rs?|themes?|tabs?|menus?|tooltips?|icons?|toasts?|"
              + "dropdowns?|checkbox(?:es)?|sidebar|navbar|ui|tui|gui|front ?end|widgets?|"
              + "banners?|spinners?|hover|scroll(?:s|ing)?|responsive|viewport|css");
  private static final Pattern DATA =
      words(
          "databases?|db|tables?|columns?|schemas?|migrations?|sql|sqlite|postgres(?:ql)?|mysql|"
              + "mongodb|duckdb|primary key|foreign key|persist(?:s|ed|ence)?|entity|entities|"
              + "fields?|records?|rows?|serializ\\w+|data model");
  private static final Pattern IMPLEMENTATION =
      words(
          "class(?:es)?|methods?|functions?|modules?|packages?|library|libraries|dependency|"
              + "dependencies|refactor\\w*|compil\\w+|lint\\w*|unit tests?|ci|docker|dockerfile|"
              + "nginx|gradle|npm|pnpm|pip|webpack|vite|eslint|pytest|junit|django|react|"
              + "typescript|python|java");
  private static final Pattern CODE_NAME = Pattern.compile("`[A-Z][a-z0-9]+(?:[A-Z][a-z0-9]+)+`");
  private static final Pattern SOURCE_PATH =
      Pattern.compile("`[^`\\s]+\\.(?:java|ts|tsx|js|py|go|rs|kt|groovy|gradle|sh)`");

  private ConcernRule() {}

  public static boolean business(String text) {
    return count(UI, text) + count(DATA, text) + implementation(text) == 0;
  }

  private static int implementation(String text) {
    return count(IMPLEMENTATION, text) + count(CODE_NAME, text) + count(SOURCE_PATH, text);
  }

  private static int count(Pattern pattern, String text) {
    return (int) pattern.matcher(text).results().count();
  }

  private static Pattern words(String alternatives) {
    return Pattern.compile(
        "(?<![\\w-])(?:" + alternatives + ")(?![\\w-])", Pattern.CASE_INSENSITIVE);
  }
}
