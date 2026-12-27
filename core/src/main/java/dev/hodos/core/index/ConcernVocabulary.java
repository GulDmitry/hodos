package dev.hodos.core.index;

import java.util.List;

public record ConcernVocabulary(
    List<String> ui, List<String> data, List<String> implementation, List<String> extensions) {

  public ConcernVocabulary {
    ui = List.copyOf(ui);
    data = List.copyOf(data);
    implementation = List.copyOf(implementation);
    extensions = List.copyOf(extensions);
  }

  public static ConcernVocabulary none() {
    return new ConcernVocabulary(List.of(), List.of(), List.of(), List.of());
  }
}
