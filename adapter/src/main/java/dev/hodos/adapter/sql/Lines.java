package dev.hodos.adapter.sql;

import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import net.sf.jsqlparser.schema.Table;

final class Lines {

  private final String file;
  private final List<String> text;

  Lines(String file, String text) {
    this.file = file;
    this.text = text.lines().map(line -> line.toLowerCase(Locale.ROOT)).toList();
  }

  int of(Table table) {
    return table.getASTNode() == null ? 1 : table.getASTNode().jjtGetFirstToken().beginLine;
  }

  Span of(String word, int from) {
    Pattern named =
        Pattern.compile(
            "(?<![a-z0-9_])" + Pattern.quote(word.toLowerCase(Locale.ROOT)) + "(?![a-z0-9_])");
    for (int line = Math.max(from, 1); line <= text.size(); line++) {
      if (named.matcher(text.get(line - 1)).find()) {
        return new Span(file, line, line);
      }
    }
    return new Span(file, from, from);
  }
}
