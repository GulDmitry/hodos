package dev.hodos.adapter.profile.lint;

import com.google.re2j.Pattern;
import com.google.re2j.PatternSyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

enum PatternPlace {
  HEADER,
  NODE,
  ID,
  MENTION;

  private List<String> reads() {
    return switch (this) {
      case HEADER, ID -> List.of();
      case NODE -> List.of("id", "title");
      case MENTION -> List.of("id", "qualifier", "prefix", "n", "to", "date");
    };
  }

  List<String> problems(String pattern, String where, List<String> needs) {
    Pattern compiled;
    try {
      compiled = Pattern.compile(pattern);
    } catch (PatternSyntaxException e) {
      return List.of(
          where + ": pattern `" + pattern + "` is refused by RE2/J: " + e.getDescription());
    }
    Set<String> groups = compiled.namedGroups().keySet();
    List<String> reads = reads();
    List<String> problems = new ArrayList<>();
    groups.stream()
        .filter(group -> this != HEADER && !reads.contains(group))
        .sorted()
        .forEach(group ->
            problems.add(
                where
                    + ": group `"
                    + group
                    + "` of pattern `"
                    + pattern
                    + "` is read by no rule; this place reads "
                    + (reads.isEmpty() ? "no group" : String.join(", ", reads))));
    if (this == MENTION && compiled.matcher("").find()) {
      problems.add(where + ": pattern `" + pattern + "` matches empty text");
    }
    needs.stream()
        .filter(group -> !groups.contains(group))
        .forEach(group ->
            problems.add(where + ": pattern `" + pattern + "` holds no group `" + group + "`"));
    return problems;
  }
}
