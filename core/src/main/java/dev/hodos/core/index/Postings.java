package dev.hodos.core.index;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

public record Postings(
    SortedMap<String, SortedMap<String, Integer>> words, SortedMap<String, Integer> lengths) {

  private static final int TITLE = 3;
  private static final int SUMMARY = 2;
  private static final int CODE = 2;
  private static final int BODY = 1;

  public Postings {
    SortedMap<String, SortedMap<String, Integer>> copied = new TreeMap<>();
    words.forEach(
        (word, nodes) -> copied.put(word, Collections.unmodifiableSortedMap(new TreeMap<>(nodes))));
    words = Collections.unmodifiableSortedMap(copied);
    lengths = Collections.unmodifiableSortedMap(new TreeMap<>(lengths));
  }

  static Postings of(List<Searched> nodes) {
    SortedMap<String, SortedMap<String, Integer>> words = new TreeMap<>();
    SortedMap<String, Integer> lengths = new TreeMap<>();
    nodes.forEach(node -> {
      lengths.put(node.id(), 0);
      add(words, lengths, node.id(), node.title(), TITLE);
      add(words, lengths, node.id(), node.summary(), SUMMARY);
      add(words, lengths, node.id(), node.code(), CODE);
      add(words, lengths, node.id(), node.body(), BODY);
    });
    return new Postings(words, lengths);
  }

  Postings plus(Map<String, String> texts) {
    SortedMap<String, SortedMap<String, Integer>> grown = new TreeMap<>();
    words.forEach((word, nodes) -> grown.put(word, new TreeMap<>(nodes)));
    SortedMap<String, SortedMap<String, Integer>> own = new TreeMap<>();
    SortedMap<String, Integer> longer = new TreeMap<>(lengths);
    texts.forEach((id, text) -> add(own, longer, id, text, SUMMARY));
    own.forEach((word, nodes) ->
        nodes.forEach((id, count) ->
            grown.computeIfAbsent(word, _ -> new TreeMap<>()).merge(id, count, Integer::sum)));
    return new Postings(grown, longer);
  }

  private static void add(
      SortedMap<String, SortedMap<String, Integer>> words,
      SortedMap<String, Integer> lengths,
      String id,
      String text,
      int weight) {
    List<String> found = Words.of(text);
    found.forEach(
        word -> words.computeIfAbsent(word, _ -> new TreeMap<>()).merge(id, weight, Integer::sum));
    lengths.merge(id, found.size() * weight, Integer::sum);
  }

  record Searched(String id, String title, String summary, String code, String body) {}
}
