package dev.hodos.check;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class StatedValues {

  private static final Pattern ONE_OF = Pattern.compile("\\bone of\\b", Pattern.CASE_INSENSITIVE);
  private static final Pattern CODE = Pattern.compile("`([^`]+)`");

  private StatedValues() {}

  static List<String> of(String line) {
    Matcher found = ONE_OF.matcher(line);
    return found.find()
        ? CODE.matcher(line.substring(found.end())).results().map(code -> code.group(1)).toList()
        : List.of();
  }
}
