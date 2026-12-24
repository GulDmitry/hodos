package dev.hodos.check;

import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.Inline;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Sentences {

  private static final Pattern SENTENCE =
      Pattern.compile(
          "(?s)\\S.*?(?:[.!?](?=\\s|$)|(?=\\s+·\\s)|(?=\\n[\\p{L}\\p{N}][\\w-]*:\\s)|$)");
  private static final Pattern SPACE = Pattern.compile("\\s+");
  private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]");

  private Sentences() {}

  static List<Sentence> of(List<Inline> prose) {
    StringBuilder text = new StringBuilder();
    NavigableMap<Integer, Integer> lines = new TreeMap<>();
    for (Inline inline : prose) {
      lines.put(text.length(), inline.span().firstLine());
      text.append(
          switch (inline) {
            case Text written -> written.text();
            case Code code -> SPACE.matcher(code.text()).replaceAll("\u00a0");
            case Link _ -> "";
            case null -> "";
          });
    }
    List<Sentence> sentences = new ArrayList<>();
    Matcher matcher = SENTENCE.matcher(text);
    while (matcher.find()) {
      sentences.add(
          new Sentence(matcher.group().strip(), lines.floorEntry(matcher.start()).getValue()));
    }
    return sentences;
  }

  record Sentence(String text, int line) {

    List<String> words() {
      return SPACE.splitAsStream(text).filter(token -> WORD.matcher(token).find()).toList();
    }
  }
}
