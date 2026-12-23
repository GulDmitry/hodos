package dev.hodos.core.index;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

final class Synonyms {

  private final List<List<List<String>>> terms;

  Synonyms(List<IndexTerm> terms) {
    this.terms =
        terms.stream()
            .map(term ->
                Stream.concat(Stream.of(term.name()), term.aliases().stream())
                    .map(Words::of)
                    .filter(words -> !words.isEmpty())
                    .toList())
            .toList();
  }

  List<String> expanded(List<String> query) {
    List<String> words = new ArrayList<>(query);
    terms.stream()
        .filter(
            names -> names.stream().anyMatch(name -> Collections.indexOfSubList(query, name) >= 0))
        .forEach(names -> names.forEach(words::addAll));
    return words;
  }
}
