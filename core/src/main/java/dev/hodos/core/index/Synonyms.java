package dev.hodos.core.index;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

final class Synonyms {

  private final IndexReads reads;

  Synonyms(IndexReads reads) {
    this.reads = reads;
  }

  List<String> expanded(List<String> query) {
    List<String> words = new ArrayList<>(query);
    query.stream()
        .distinct()
        .flatMap(word -> reads.terms(word).stream())
        .distinct()
        .sorted(Comparator.comparing(IndexTerm::name).thenComparing(IndexTerm::node))
        .map(term ->
            Stream.concat(Stream.of(term.name()), term.aliases().stream())
                .map(Words::of)
                .filter(names -> !names.isEmpty())
                .toList())
        .filter(
            names -> names.stream().anyMatch(name -> Collections.indexOfSubList(query, name) >= 0))
        .forEach(names -> names.forEach(words::addAll));
    return words;
  }
}
