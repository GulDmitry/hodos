package dev.hodos.rules;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

final class KindRows {

  private static final Pattern TICKED = Pattern.compile("`([^`]+)`");
  private static final Pattern CLASS_NAME = Pattern.compile("[A-Z][A-Za-z0-9]*");
  private static final Pattern PATH =
      Pattern.compile("(core|check|nav|advise|proof|adapter|cli)/\\S*");

  private KindRows() {}

  static List<Row> of(String page) {
    int start = page.indexOf("## The kinds");
    int end = page.indexOf("\n## ", start + 1);
    return page.substring(start, end < 0 ? page.length() : end)
        .lines()
        .filter(line -> line.startsWith("| ") && !line.startsWith("| kind "))
        .map(KindRows::row)
        .toList();
  }

  private static Row row(String line) {
    List<String> cells = Arrays.stream(line.split("\\s\\|\\s", -1)).map(String::strip).toList();
    return new Row(cells.get(0).substring(1).strip(), cells.get(2), cells.get(3), line);
  }

  static List<String> ticked(String cell) {
    return TICKED.matcher(cell).results().map(found -> found.group(1)).toList();
  }

  record Row(String kind, String interfaceCell, String implementationCell, String line) {

    List<String> tokens() {
      return ticked(line).stream()
          .filter(token -> CLASS_NAME.matcher(token).matches() || PATH.matcher(token).matches())
          .filter(token -> !token.contains("<"))
          .toList();
    }

    List<String> interfaces() {
      return ticked(interfaceCell).stream().filter(token -> token.contains("/")).toList();
    }

    List<String> places() {
      return ticked(implementationCell).stream().filter(token -> token.contains("/")).toList();
    }
  }
}
