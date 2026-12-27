package dev.hodos.core.index;

import dev.hodos.core.digest.Sha256;
import dev.hodos.core.port.Embedder;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

public record Vectors(String model, SortedMap<String, Vector> vectors) {

  public Vectors {
    vectors = Collections.unmodifiableSortedMap(new TreeMap<>(vectors));
  }

  public static Vectors none() {
    return new Vectors("", new TreeMap<>());
  }

  public Vectors refreshed(String named, SortedMap<String, String> texts, Embedder embedder) {
    SortedMap<String, Vector> kept = new TreeMap<>();
    texts.forEach((id, text) -> {
      String hash = Sha256.of(text);
      Vector before = vectors.get(id);
      kept.put(
          id,
          named.equals(model) && before != null && before.hash().equals(hash)
              ? before
              : new Vector(hash, embedder.embed(text)));
    });
    return new Vectors(named, kept);
  }
}
