package dev.hodos.adapter.targets;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

final class ShellWords {

  private ShellWords() {}

  static List<String> words(String segment) {
    List<String> words =
        new ArrayList<>(
            Arrays.stream(segment.strip().split("\\s+"))
                .map(word -> word.replaceAll("^['\"]|['\"]$", ""))
                .filter(word -> !word.isEmpty())
                .toList());
    while (!words.isEmpty() && words.getFirst().matches("[A-Za-z_]\\w*=.*")) {
      words.removeFirst();
    }
    return words;
  }

  static List<String> arguments(List<String> words, Set<String> valued) {
    List<String> kept = new ArrayList<>();
    Iterator<String> each = words.iterator();
    while (each.hasNext()) {
      String word = each.next();
      if (word.startsWith(">") || word.startsWith("2>")) {
        break;
      }
      if (valued.contains(word)) {
        if (each.hasNext()) {
          each.next();
        }
      } else if (!word.startsWith("-")) {
        kept.add(word);
      }
    }
    return kept;
  }
}
