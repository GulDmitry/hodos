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

  private static final String JOINER = "\u2060";
  private static final String KEY = "\\p{L}[\\w-]*" + JOINER + "?:\\s";
  private static final String ABBREVIATION = "(?<!\\b(?i:e\\.g|i\\.e|etc|cf|vs))";
  private static final String BODY =
      "(?s)[^\\s"
          + Text.LINE_END
          + "].*?(?:"
          + ABBREVIATION
          + "[.!?][)\\]\"'’”]*(?=\\s|$)|(?=\\s+·\\s)|(?="
          + Text.LINE_END
          + ")";
  private static final Pattern SENTENCE = Pattern.compile(BODY + "|$)");
  // A paragraph opening with a key is a list of fields: each line opening with a key starts one.
  private static final Pattern FIELD = Pattern.compile(BODY + "|(?=\\n" + KEY + ")|$)");
  private static final Pattern FIELDS = Pattern.compile("\\s*" + KEY);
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
            case Code code -> SPACE.matcher(code.text()).replaceAll("\u00a0") + JOINER;
            case Link _ -> "";
            case null -> "";
          });
    }
    List<Sentence> sentences = new ArrayList<>();
    Matcher matcher = (FIELDS.matcher(text).lookingAt() ? FIELD : SENTENCE).matcher(text);
    while (matcher.find()) {
      sentences.add(
          new Sentence(
              matcher.group().replace(JOINER, "").strip(),
              lines.floorEntry(matcher.start()).getValue()));
    }
    return sentences;
  }

  record Sentence(String text, int line) {

    List<String> words() {
      return SPACE.splitAsStream(text).filter(token -> WORD.matcher(token).find()).toList();
    }
  }
}
