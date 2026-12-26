package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.SourceQueries;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class SharedReadsTest {

  @Test
  void threeLayersOverFourFilesParseEachFileOnce() {
    TreeSitterQueries real = new TreeSitterQueries();
    List<String> parses = new ArrayList<>();
    SourceQueries counting =
        (language, file, text) -> {
          parses.add(file);
          return real.parse(language, file, text);
        };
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

    assertThat(parses).hasSize(4);
  }

  @Test
  void sameQueryOnTheSameFileRunsOnceAcrossLayers() {
    TreeSitterQueries real = new TreeSitterQueries();
    List<String> runs = new ArrayList<>();
    SourceQueries counting =
        (language, file, text) -> {
          SourceQueries.Parsed parsed = real.parse(language, file, text);
          return new SourceQueries.Parsed() {
            @Override
            public SourceQueries.Result run(String query) {
              runs.add(query);
              return parsed.run(query);
            }

            @Override
            public void close() {
              parsed.close();
            }
          };
        };
    TreeMap<String, String> sources = new TreeMap<>(Map.of("A.java", "class A {}\n"));

    try (SharedReads shared = new SharedReads(counting)) {
      new JpaFacts(shared, sources);
      new SpringFacts(shared, sources);
      new CallFacts(shared, sources);
    }

    assertThat(runs).filteredOn("java/constants"::equals).hasSize(1);
  }
}
