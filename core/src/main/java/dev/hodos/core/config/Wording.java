package dev.hodos.core.config;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

public record Wording(List<String> markers, SortedMap<String, List<String>> smells) {

  public Wording {
    markers = List.copyOf(markers);
    SortedMap<String, List<String>> copied = new TreeMap<>();
    smells.forEach((kind, words) -> copied.put(kind, List.copyOf(words)));
    smells = Collections.unmodifiableSortedMap(copied);
  }

  public static Wording none() {
    return new Wording(List.of(), new TreeMap<>(Map.of()));
  }
}
