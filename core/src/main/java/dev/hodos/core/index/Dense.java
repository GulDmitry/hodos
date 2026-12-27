package dev.hodos.core.index;

import dev.hodos.core.port.Embedder;
import dev.hodos.core.port.ModelException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public final class Dense {

  private final Vectors vectors;
  private final Embedder embedder;
  private final int nearest;

  public Dense(Vectors vectors, Embedder embedder, int nearest) {
    this.vectors = vectors;
    this.embedder = embedder;
    this.nearest = nearest;
  }

  public static Dense off() {
    return new Dense(Vectors.none(), _ -> List.of(), 0);
  }

  public boolean on() {
    return !vectors.vectors().isEmpty();
  }

  public List<String> ranked(String query) {
    if (!on()) {
      return List.of();
    }
    List<Double> asked = embedder.embed(query);
    return vectors.vectors().entrySet().stream()
        .map(each -> Map.entry(each.getKey(), cosine(asked, each)))
        .sorted(
            Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry.comparingByKey()))
        .limit(nearest)
        .map(Map.Entry::getKey)
        .toList();
  }

  private static double cosine(List<Double> asked, Map.Entry<String, Vector> node) {
    List<Double> held = node.getValue().values();
    if (asked.size() != held.size()) {
      throw new ModelException(
          "the query's vector holds "
              + asked.size()
              + " values and the vector of `"
              + node.getKey()
              + "` "
              + held.size()
              + "; refresh the vectors with one embedding model");
    }
    double dot =
        IntStream.range(0, asked.size()).mapToDouble(at -> asked.get(at) * held.get(at)).sum();
    double norms = norm(asked) * norm(held);
    return norms == 0 ? 0 : dot / norms;
  }

  private static double norm(List<Double> vector) {
    return Math.sqrt(vector.stream().mapToDouble(value -> value * value).sum());
  }
}
