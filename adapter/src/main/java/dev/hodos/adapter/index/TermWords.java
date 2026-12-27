package dev.hodos.adapter.index;

import dev.hodos.core.index.IndexTerm;
import dev.hodos.core.index.Words;
import java.util.SortedSet;
import java.util.TreeSet;

/** The words a term is found by: those of its name and of each alias. */
final class TermWords {

  private TermWords() {}

  static SortedSet<String> of(IndexTerm term) {
    SortedSet<String> words = new TreeSet<>(Words.of(term.name()));
    term.aliases().forEach(alias -> words.addAll(Words.of(alias)));
    return words;
  }
}
