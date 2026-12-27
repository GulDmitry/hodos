package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SourceQueries;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class SpringFactsTest {

  @Test
  void methodMappingUnderClassPrefixIsOneOperationWithTheJoinedPath() {
    SpringFacts facts =
        new SpringFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "A.java",
                    """
                    @RequestMapping("/orders")
                    class A {
                      @GetMapping("/{id}")
                      @PreAuthorize("hasRole('READ')")
                      void one() {}
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .singleElement()
        .satisfies(node -> {
          assertThat(node.id().value()).isEqualTo("#operation:spring:GET /orders/{id}");
          assertThat(node.fields())
              .containsEntry("permission", "hasRole('READ')")
              .doesNotContainKey("unresolved");
          assertThat(node.span().firstLine()).isEqualTo(3);
        });
  }

  @Test
  void methodMappingWithOneWrittenPathAndNoClassPrefixIsResolved() {
    SpringFacts facts =
        new SpringFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "A.java",
                    """
                    class A {
                      @GetMapping("/orders")
                      void list() {}
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .singleElement()
        .satisfies(node -> assertThat(node.fields()).doesNotContainKey("unresolved"));
  }

  @Test
  void pathHeldByConstantOfItsFileIsResolved() {
    SpringFacts facts =
        new SpringFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "A.java",
                    """
                    @RequestMapping(value = BASE, method = RequestMethod.PUT)
                    class A {
                      static final String BASE = "/base";
                      static final String ONE = "/one";
                      @RequestMapping(path = ONE, method = RequestMethod.PUT)
                      void one() {}
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .singleElement()
        .satisfies(node ->
            assertThat(node.fields())
                .containsEntry("verb", "PUT")
                .containsEntry("path", "/base/one")
                .doesNotContainKey("unresolved"));
  }

  @Test
  void pathHeldByAnotherFilesConstantIsAnOperationMarkedUnresolved() {
    SpringFacts facts =
        new SpringFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "A.java",
                    """
                    class A {
                      @DeleteMapping(Other.PATH)
                      void drop() {}
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .singleElement()
        .satisfies(node -> {
          assertThat(node.fields()).containsEntry("unresolved", "true");
          assertThat(node.id().value()).isEqualTo("#operation:spring:DELETE /");
        });
  }

  @Test
  void listenerNamesItsQueue() {
    SpringFacts facts =
        new SpringFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "A.java",
                    """
                    class A {
                      @RabbitListener(queues = "orders.in")
                      void on() {}
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .singleElement()
        .satisfies(node -> {
          assertThat(node.id().value()).isEqualTo("#message:spring:orders.in");
          assertThat(node.fields()).containsEntry("direction", "consume");
        });
  }

  @Test
  void severalQueriesOfOneLanguageReadOneFileWithOneParse() {
    TreeSitterQueries real = new TreeSitterQueries();
    List<String> parsed = new ArrayList<>();
    SourceQueries counting =
        (language, file, text) -> {
          parsed.add(file);
          return real.parse(language, file, text);
        };

    new SpringFacts(
        counting,
        new TreeMap<>(
            Map.of(
                "A.java",
                """
                @RequestMapping("/orders")
                class A {
                  @GetMapping("/{id}")
                  void one() {}
                }
                """)));

    assertThat(parsed).containsExactly("A.java");
  }

  @Test
  void listenerWithAnAddressFromAnotherFileIsNoMessage() {
    SpringFacts facts =
        new SpringFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "A.java",
                    """
                    class A {
                      @RabbitListener(queues = Queues.ORDERS)
                      void on() {}
                    }
                    """)));

    assertThat(facts.facts().nodes()).isEmpty();
  }

  @Test
  void eachOperationKeepsThePermissionOfItsOwnMethod() {
    SpringFacts facts =
        new SpringFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "A.java",
                    """
                    class A {
                      @GetMapping("/a")
                      @PreAuthorize("hasRole('READ')")
                      void one() {}
                      @GetMapping("/b")
                      @PreAuthorize("hasRole('WRITE')")
                      void two() {}
                      @GetMapping("/c")
                      void three() {}
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value(), node -> node.fields().get("permission"))
        .containsExactlyInAnyOrder(
            org.assertj.core.groups.Tuple.tuple("#operation:spring:GET /a", "hasRole('READ')"),
            org.assertj.core.groups.Tuple.tuple("#operation:spring:GET /b", "hasRole('WRITE')"),
            org.assertj.core.groups.Tuple.tuple("#operation:spring:GET /c", null));
  }

  @Test
  void mappingFileDeclaresOperationAndMessageKindsAndNamesItsOperations() {
    SpringFacts facts =
        new SpringFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "A.java",
                    """
                    class A {
                      @GetMapping("/a")
                      void one() {}
                    }
                    """)));

    assertThat(facts.kinds()).containsExactlyInAnyOrder(NodeKind.OPERATION, NodeKind.MESSAGE);
    assertThat(facts.named("GET /a")).isPresent();
    assertThat(facts.named("GET /b")).isEmpty();
  }

  @Test
  void fileWithoutMappingOrListenerDeclaresNoKind() {
    assertThat(
            new SpringFacts(
                    new TreeSitterQueries(), new TreeMap<>(Map.of("A.java", "class A {}\n")))
                .kinds())
        .isEmpty();
  }
}
