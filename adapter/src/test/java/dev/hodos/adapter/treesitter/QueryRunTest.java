package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class QueryRunTest {

  @Test
  void aRunOfOneLanguageParsesOnlyTheFilesOfThatLanguage() {
    FakeCountingQueries counting = new FakeCountingQueries();
    SortedMap<String, String> sources =
        new TreeMap<>(
            Map.of(
                "web/order.ts", "export class OrderView {}\n",
                "web/notes.json", "{}\n",
                "src/A.java", "class A {}\n",
                "src/B.php", "<?php\nclass B {}\n"));

    try (QueryRun run = new QueryRun(counting, sources)) {
      run.hits("typescript", "typescript/types");
      run.hits("java", "java/constants");
      run.hits("php", "php/types");
    }

    assertThat(counting.parsedFiles())
        .containsExactlyInAnyOrder("web/order.ts", "src/A.java", "src/B.php");
  }

  @Test
  void closedRunClosesEveryParseItHeldAndParsesAgainWhenAskedAfterwards() {
    FakeCountingQueries counting = new FakeCountingQueries();
    SortedMap<String, String> sources = new TreeMap<>(Map.of("src/A.java", "class A {}\n"));

    QueryRun run = new QueryRun(counting, sources);
    try (run) {
      run.hits("java", "java/constants");
    }
    try (run) {
      run.hits("java", "jpa/classes");
    }

    assertThat(counting.closedFiles()).containsExactly("src/A.java", "src/A.java");
    assertThat(counting.parsedFiles()).containsExactly("src/A.java", "src/A.java");
  }
}
