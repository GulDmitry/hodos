package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class SharedReadsTest {

  @Test
  void threeLayersOverFourFilesParseEachFileOnce() {
    FakeCountingQueries counting = new FakeCountingQueries();
    TreeMap<String, String> sources =
        new TreeMap<>(
            Map.of(
                "A.java", "@Entity class A { int x; }\n",
                "B.java", "@Service class B {}\n",
                "C.java", "class C {}\n",
                "D.java", "class D {}\n"));

    try (SharedReads shared = new SharedReads(counting)) {
      new JpaFacts(shared, sources);
      new SpringFacts(shared, sources);
      new QueryLayer(shared, sources, List.of("spring/components"));
    }

    assertThat(counting.parsedFiles()).hasSize(4);
  }

  @Test
  void sameQueryOnTheSameFileRunsOnceAcrossLayers() {
    FakeCountingQueries counting = new FakeCountingQueries();
    TreeMap<String, String> sources = new TreeMap<>(Map.of("A.java", "class A {}\n"));

    try (SharedReads shared = new SharedReads(counting)) {
      new JpaFacts(shared, sources);
      new SpringFacts(shared, sources);
      new CallFacts(shared, sources);
    }

    assertThat(counting.queries()).filteredOn("java/constants"::equals).hasSize(1);
  }
}
