package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.port.Embedder;
import dev.hodos.core.port.ModelException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class DenseTest {

  @Test
  void noVectorsCallsNoModel() {
    List<String> asked = new ArrayList<>();
    Embedder recording =
        text -> {
          asked.add(text);
          return List.of(1.0);
        };

    List<String> ranked = new Dense(Vectors.none(), recording, 10).ranked("links");

    assertThat(ranked).isEmpty();
    assertThat(asked).isEmpty();
  }

  @Test
  void nodeNearestTheQueryRanksFirstAndOneWithNoDirectionBeforeAnOpposite() {
    Vectors vectors =
        new Vectors(
            "m1",
            new TreeMap<>(
                Map.of(
                    "a", new Vector("h", List.of(-1.0, 0.0)),
                    "b", new Vector("h", List.of(0.0, 0.0)),
                    "c", new Vector("h", List.of(3.0, 1.0)))));

    List<String> ranked = new Dense(vectors, _ -> List.of(0.9, 0.1), 10).ranked("links");

    assertThat(ranked).containsExactly("c", "b", "a");
  }

  @Test
  void nodeAtTheAngleOfTheQueryRanksBeforeLongerOneAtWiderAngle() {
    Vectors vectors =
        new Vectors(
            "m1",
            new TreeMap<>(
                Map.of(
                    "a", new Vector("h", List.of(10.0, 10.0)),
                    "b", new Vector("h", List.of(1.0, 0.0)))));

    List<String> ranked = new Dense(vectors, _ -> List.of(1.0, 0.0), 10).ranked("links");

    assertThat(ranked).containsExactly("b", "a");
  }

  @Test
  void onlyTheNearestNodesTheCapAllowsAreRanked() {
    Vectors vectors =
        new Vectors(
            "m1",
            new TreeMap<>(
                Map.of(
                    "a", new Vector("h", List.of(-1.0, 0.0)),
                    "b", new Vector("h", List.of(1.0, 1.0)),
                    "c", new Vector("h", List.of(1.0, 0.0)))));

    List<String> ranked = new Dense(vectors, _ -> List.of(1.0, 0.0), 2).ranked("links");

    assertThat(ranked).containsExactly("c", "b");
  }

  @Test
  void vectorsOfDifferentLengthsFailAsModelErrorNamingBoth() {
    Vectors vectors =
        new Vectors("m1", new TreeMap<>(Map.of("a", new Vector("h", List.of(1.0, 0.0)))));
    Dense dense = new Dense(vectors, _ -> List.of(1.0, 0.0, 0.0), 10);

    assertThatThrownBy(() -> dense.ranked("links"))
        .isInstanceOf(ModelException.class)
        .hasMessage(
            "the query's vector holds 3 values and the vector of `a` 2; refresh the vectors with"
                + " one embedding model");
  }
}
