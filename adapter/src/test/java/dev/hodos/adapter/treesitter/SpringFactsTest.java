package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class SpringFactsTest {

  @Test
  void methodMappingUnderAClassPrefixIsOneOperationWithTheJoinedPath() {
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
  void pathHeldByAConstantOfItsFileIsResolved() {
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
}
