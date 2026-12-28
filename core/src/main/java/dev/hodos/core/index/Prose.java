package dev.hodos.core.index;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

record Prose(List<Word> words) {

  private static final char CODE = '`';
  private static final String ENDS = ".!?";

  Prose {
    words = List.copyOf(words);
  }

  static Prose of(String text) {
    BitSet code = new BitSet();
    boolean inCode = false;
    for (int at = 0; at < text.length(); at++) {
      boolean tick = text.charAt(at) == CODE;
      if (tick || inCode) {
        code.set(at);
      }
      inCode ^= tick;
    }
    return of(text, code, new BitSet());
  }

  static Prose of(String text, BitSet code, BitSet link) {
    List<Word> words = new ArrayList<>();
    StringBuilder word = new StringBuilder();
    boolean ends = false;
    for (int at = 0; at <= text.length(); at++) {
      boolean whole = code.get(at) || link.get(at);
      if (at == text.length() || (!whole && Character.isWhitespace(text.charAt(at)))) {
        if (!word.isEmpty()) {
          words.add(new Word(word.toString().replaceAll("\\s+", " "), ends));
          word.setLength(0);
        }
      } else {
        word.append(text.charAt(at));
        ends = !code.get(at) && ENDS.indexOf(text.charAt(at)) >= 0;
      }
    }
    return new Prose(words);
  }

  List<Prose> sentences() {
    List<Prose> sentences = new ArrayList<>();
    List<Word> sentence = new ArrayList<>();
    for (Word word : words) {
      sentence.add(word);
      if (word.ends()) {
        sentences.add(new Prose(sentence));
        sentence.clear();
      }
    }
    sentences.add(new Prose(sentence));
    return sentences;
  }

  String text() {
    return String.join(" ", words.stream().map(Word::text).toList());
  }

  record Word(String text, boolean ends) {}
}
