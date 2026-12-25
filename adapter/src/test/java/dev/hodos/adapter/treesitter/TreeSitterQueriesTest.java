package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceQueries.Result;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class TreeSitterQueriesTest {

  @Test
  void captureOfAnAnnotationLiteralIsANodeWithItsSpan() {
    QueryLayer layer =
        new QueryLayer(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "A.java",
                    "class A {\n  // ünï\n  @GetMapping(\"/orders\")\n  void list() {}\n}\n")),
            List.of("test/ops"));

    assertThat(layer.facts().nodes())
        .singleElement()
        .satisfies(node -> {
          assertThat(node.id().value()).isEqualTo("#operation:test:/orders");
          assertThat(node.span()).isEqualTo(new Span("A.java", 3, 3));
          assertThat(node.fields()).containsEntry("verb", "GetMapping");
        });
  }

  @Test
  void queryFileNamingAnUnknownKindIsRefusedNamingIt() {
    assertThatThrownBy(() ->
            QueryFile.parse("test/unknown-kind", TreeSitterQueries.source("test/unknown-kind")))
        .hasMessageContaining("gizmo");
  }

  @Test
  void sourceThatDoesNotParseIsAParseErrorNamingTheFile() {
    QueryLayer layer =
        new QueryLayer(
            new TreeSitterQueries(),
            new TreeMap<>(Map.of("B.java", "class {\n")),
            List.of("test/ops"));

    assertThat(layer.facts().diagnostics())
        .singleElement()
        .isEqualTo(new Diagnostic("parse-error", "B.java", List.of(new Span("B.java", 1, 1))));
  }

  @Test
  void twoReadsOfOneFileGiveEqualCaptures() {
    TreeSitterQueries queries = new TreeSitterQueries();
    String source = "class A {\n  @GetMapping(\"/orders\")\n  void list() {}\n}\n";

    Result first = queries.run("java", "spring/method-mappings", "A.java", source);
    Result second = queries.run("java", "spring/method-mappings", "A.java", source);

    assertThat(first.matches()).isNotEmpty().isEqualTo(second.matches());
  }
}
