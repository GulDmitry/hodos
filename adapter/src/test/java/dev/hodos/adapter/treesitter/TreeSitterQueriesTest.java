package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceQueries.Result;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class TreeSitterQueriesTest {

  @Test
  void captureOfAnAnnotationLiteralIsNodeWithItsSpan() {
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
  void twoClassesOfOneSimpleNameInTwoPackagesAreTwoComponents() {
    QueryLayer layer =
        new QueryLayer(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "a/Pay.java",
                    "package a.b;\n@Service\nclass Pay {}\n",
                    "c/Pay.java",
                    "package c.d;\n@Service\nclass Pay {}\n")),
            List.of("spring/components"));

    assertThat(layer.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder("#component:spring:a.b.Pay", "#component:spring:c.d.Pay");
  }

  @Test
  void componentOutsideAnyPackageShowsNoDisplayAndOneInsideOneShowsItsStackAndName() {
    QueryLayer alone =
        new QueryLayer(
            new TreeSitterQueries(),
            new TreeMap<>(Map.of("a/Pay.java", "@Service\nclass Pay {}\n")),
            List.of("spring/components"));
    QueryLayer shared =
        new QueryLayer(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "a/Pay.java",
                    "package a.b;\n@Service\nclass Pay {}\n",
                    "c/Pay.java",
                    "package c.d;\n@Service\nclass Pay {}\n")),
            List.of("spring/components"));

    assertThat(alone.facts().nodes())
        .singleElement()
        .satisfies(node -> assertThat(node.fields()).doesNotContainKey("display"));
    assertThat(shared.facts().nodes())
        .allSatisfy(node -> assertThat(node.fields()).containsEntry("display", "spring:Pay"));
  }

  @Test
  void layerOverNoSourceClaimsNoKindAndOverOneSourceClaimsTheKindOfItsQueries() {
    QueryLayer none =
        new QueryLayer(new TreeSitterQueries(), new TreeMap<>(), List.of("spring/components"));
    QueryLayer some =
        new QueryLayer(
            new TreeSitterQueries(),
            new TreeMap<>(Map.of("A.java", "class A {}\n")),
            List.of("spring/components"));

    assertThat(none.kinds()).isEmpty();
    assertThat(some.kinds()).containsExactly(NodeKind.COMPONENT);
  }

  @Test
  void fileWithoutTheAnchorOfQueryIsNotQueriedYetStillReportedWhenItDoesNotParse() {
    FakeCountingQueries counting = new FakeCountingQueries();
    SortedMap<String, String> sources =
        new TreeMap<>(
            Map.of(
                "A.php", "<?php\nnamespace App;\nclass A {}\n",
                "B.php", "<?php\nclass B {}\n",
                "C.php", "<?php\nclass {\n"));

    try (QueryRun run = new QueryRun(counting, sources)) {
      assertThat(run.hits("php", "php/namespace")).hasSize(1);
      assertThat(run.diagnostics())
          .singleElement()
          .isEqualTo(new Diagnostic("unparsed-source", "C.php", List.of(new Span("C.php", 2, 2))));
    }

    assertThat(counting.queriedFiles()).containsExactly("A.php");
  }

  @Test
  void queryFileNamingAnUnknownKindIsRefusedNamingIt() {
    assertThatThrownBy(() ->
            QueryFile.parse("test/unknown-kind", TreeSitterQueries.source("test/unknown-kind")))
        .hasMessageContaining("gizmo");
  }

  @Test
  void sourceThatDoesNotParseIsAnUnparsedSourceNamingTheFile() {
    QueryLayer layer =
        new QueryLayer(
            new TreeSitterQueries(),
            new TreeMap<>(Map.of("B.java", "class {\n")),
            List.of("test/ops"));

    assertThat(layer.facts().diagnostics())
        .singleElement()
        .isEqualTo(new Diagnostic("unparsed-source", "B.java", List.of(new Span("B.java", 1, 1))));
  }

  @Test
  void twoReadsOfOneFileGiveEqualCaptures() {
    TreeSitterQueries queries = new TreeSitterQueries();
    String source = "class A {\n  @GetMapping(\"/orders\")\n  void list() {}\n}\n";

    Result first = queries.run("java", "spring/method-mappings", "A.java", source);
    Result second = queries.run("java", "spring/method-mappings", "A.java", source);

    assertThat(first.matches()).isNotEmpty().isEqualTo(second.matches());
  }

  @Test
  void phpPropertyPromotedAsReadonlyPrivateIsReadAsPrivateReadonly() {
    TreeSitterQueries queries = new TreeSitterQueries();
    String before =
        "<?php\nclass Order {\n  public function __construct(readonly private string $id) {}\n}\n";
    String after = before.replace("readonly private", "private readonly");

    Result first = queries.run("php", "php/types", "Order.php", before);
    Result second = queries.run("php", "php/types", "Order.php", after);

    assertThat(first.parseError()).isEmpty();
    assertThat(first.matches()).isNotEmpty().isEqualTo(second.matches());
  }
}
