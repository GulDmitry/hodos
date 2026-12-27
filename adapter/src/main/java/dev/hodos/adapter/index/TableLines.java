package dev.hodos.adapter.index;

import java.util.Comparator;

/**
 * One line of a table or a sorted run: a key and a value, each with tab, newline and backslash
 * escaped.
 */
final class TableLines {

  static final Comparator<Row> ORDER = Comparator.comparing(Row::key).thenComparing(Row::value);

  private static final char ESCAPE = '\\';

  private TableLines() {}

  static String line(Row row) {
    return escape(row.key()) + "\t" + escape(row.value());
  }

  static Row row(String line) {
    int tab = line.indexOf('\t');
    return new Row(unescape(line.substring(0, tab)), unescape(line.substring(tab + 1)));
  }

  private static String escape(String text) {
    StringBuilder out = new StringBuilder(text.length() + 8);
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      switch (c) {
        case '\\' -> out.append("\\\\");
        case '\t' -> out.append("\\t");
        case '\n' -> out.append("\\n");
        case '\r' -> out.append("\\r");
        default -> out.append(c);
      }
    }
    return out.toString();
  }

  private static String unescape(String text) {
    if (text.indexOf(ESCAPE) < 0) {
      return text;
    }
    StringBuilder out = new StringBuilder(text.length());
    int at = 0;
    while (at < text.length()) {
      char c = text.charAt(at);
      if (c == ESCAPE) {
        out.append(unescaped(text.charAt(at + 1)));
        at += 2;
      } else {
        out.append(c);
        at++;
      }
    }
    return out.toString();
  }

  private static char unescaped(char next) {
    return switch (next) {
      case 't' -> '\t';
      case 'n' -> '\n';
      case 'r' -> '\r';
      default -> next;
    };
  }

  record Row(String key, String value) {}
}
