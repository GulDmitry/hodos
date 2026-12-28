package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.Embedder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class VectorsTest {

  @Test
  void changedSourceRecomputesOnlyItsVector() {
    Vectors before =
        Vectors.none()
            .refreshed("m1", new TreeMap<>(Map.of("a", "A", "b", "B")), _ -> List.of(1.0));
    List<String> asked = new ArrayList<>();
    Embedder recording =
        text -> {
          asked.add(text);
          return List.of(2.0);
        };

    Vectors after = before.refreshed("m1", new TreeMap<>(Map.of("a", "A", "b", "B2")), recording);

    assertThat(asked).containsExactly("B2");
    assertThat(after.vectors().values())
        .extracting(Vector::values)
        .containsExactly(List.of(1.0), List.of(2.0));
  }

  @Test
  void anotherEmbeddingModelRecomputesEveryVector() {
    Vectors before =
        Vectors.none().refreshed("m1", new TreeMap<>(Map.of("a", "A")), _ -> List.of(1.0));

    Vectors after = before.refreshed("m2", new TreeMap<>(Map.of("a", "A")), _ -> List.of(2.0));

    assertThat(after.model()).isEqualTo("m2");
    assertThat(after.vectors().values()).extracting(Vector::values).containsExactly(List.of(2.0));
  }
}
