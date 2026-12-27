package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PhpRoutesTest {

  @Test
  void childRouteIsJoinedToItsParentsPath() {
    PhpRoutes routes =
        new PhpRoutes(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "module.config.php",
                    """
                    <?php
                    return ['router' => ['routes' => [
                      'home' => [
                        'type' => 'Literal',
                        'options' => ['route' => '/home'],
                        'child_routes' => [
                          'x' => [
                            'type' => 'Segment',
                            'options' => ['route' => '/x/:id'],
                          ],
                        ],
                      ],
                    ]]];
                    """)));

    assertThat(routes.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactly("#operation:php:ANY /home", "#operation:php:ANY /home/x/:id");

    assertThat(routes.facts().nodes())
        .allSatisfy(node -> assertThat(node.fields()).doesNotContainKey("unresolved"));
  }

  @Test
  void childRouteIsJoinedToItsParentsPathWhenTheParentNamesItsOptionsAfterItsChildren() {
    PhpRoutes routes =
        new PhpRoutes(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "module.config.php",
                    """
                    <?php
                    return ['router' => ['routes' => [
                      'home' => [
                        'type' => 'Literal',
                        'child_routes' => [
                          'x' => [
                            'type' => 'Segment',
                            'options' => ['route' => '/x/:id'],
                          ],
                        ],
                        'options' => ['route' => '/home'],
                      ],
                    ]]];
                    """)));

    assertThat(routes.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder("#operation:php:ANY /home", "#operation:php:ANY /home/x/:id");
  }

  @Test
  void childRouteEndingOnTheLastLineOfItsParentIsStillJoinedAfterIt() {
    PhpRoutes routes =
        new PhpRoutes(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "module.config.php",
                    """
                    <?php
                    return ['router' => ['routes' => [
                      'home' => [
                        'child_routes' => ['x' => ['options' => ['route' => '/x/:id']]], 'options' => ['route' => '/home']],
                    ]]];
                    """)));

    assertThat(routes.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder("#operation:php:ANY /home", "#operation:php:ANY /home/x/:id");
  }

  @Test
  void routeKeyedByClassConstantIsMarkedUnresolved() {
    PhpRoutes routes =
        new PhpRoutes(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "module.config.php",
                    """
                    <?php
                    return ['router' => ['routes' => [
                      'y' => [
                        'options' => [
                          'route' => self::PATH,
                        ],
                      ],
                    ]]];
                    """)));

    assertThat(routes.facts().nodes())
        .singleElement()
        .satisfies(node -> assertThat(node.fields()).containsEntry("unresolved", "true"));
  }

  @Test
  void childRoutesOfRouteFileReturningItsParentKeepTheParentPath() {
    PhpRoutes routes =
        new PhpRoutes(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "config/route.a.config.php",
                    """
                    <?php
                    return [
                      'type' => 'Literal',
                      'options' => ['route' => '/orders'],
                      'child_routes' => [
                        'save' => [
                          'type' => 'Literal',
                          'options' => ['route' => '/save'],
                        ],
                      ],
                    ];
                    """,
                    "config/route.b.config.php",
                    """
                    <?php
                    return [
                      'type' => 'Literal',
                      'options' => ['route' => '/offers'],
                      'child_routes' => [
                        'save' => [
                          'type' => 'Literal',
                          'options' => ['route' => '/save'],
                        ],
                      ],
                    ];
                    """)));

    assertThat(routes.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder(
            "#operation:php:ANY /orders",
            "#operation:php:ANY /orders/save",
            "#operation:php:ANY /offers",
            "#operation:php:ANY /offers/save");
  }

  @Test
  void routeFileIncludedUnderParentTakesTheParentsPathPerIncludingModule() {
    PhpRoutes routes =
        new PhpRoutes(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "admin/config/router.php",
                    """
                    <?php
                    return ['routes' => [
                      'admin' => [
                        'options' => ['route' => '/admin'],
                        'child_routes' => ['gcc' => include 'router.gcc.php'],
                      ],
                    ]];
                    """,
                    "admin/config/router.gcc.php",
                    """
                    <?php
                    return [
                      'options' => ['route' => '/gcc'],
                      'child_routes' => [
                        'list' => ['options' => ['route' => '/list']],
                      ],
                    ];
                    """,
                    "insurer/config/router.php",
                    """
                    <?php
                    return ['routes' => [
                      'insurer' => [
                        'options' => ['route' => '/insurer'],
                        'child_routes' => ['gcc' => include 'router.gcc.php'],
                      ],
                    ]];
                    """,
                    "insurer/config/router.gcc.php",
                    """
                    <?php
                    return [
                      'options' => ['route' => '/gcc'],
                      'child_routes' => [
                        'list' => ['options' => ['route' => '/list']],
                      ],
                    ];
                    """)));

    assertThat(routes.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder(
            "#operation:php:ANY /admin",
            "#operation:php:ANY /admin/gcc",
            "#operation:php:ANY /admin/gcc/list",
            "#operation:php:ANY /insurer",
            "#operation:php:ANY /insurer/gcc",
            "#operation:php:ANY /insurer/gcc/list");

    assertThat(routes.facts().nodes())
        .allSatisfy(node -> assertThat(node.fields()).doesNotContainKey("unresolved"));
  }

  @Test
  void fileWithoutRouteDeclaresNoOperationKind() {
    assertThat(
            new PhpRoutes(new TreeSitterQueries(), new TreeMap<>(Map.of("a.php", "<?php\n")))
                .kinds())
        .isEmpty();
  }

  @Test
  void fileWithRouteDeclaresTheOperationKind() {
    PhpRoutes routes =
        new PhpRoutes(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "C.php",
                    """
                    <?php
                    class C {
                        #[Route('/orders')]
                        public function list() {}
                    }
                    """)));

    assertThat(routes.kinds()).containsExactly(NodeKind.OPERATION);
    assertThat(routes.named("ANY /orders")).isPresent();
    assertThat(routes.named("GET /nowhere")).isEmpty();
  }

  @Test
  void routeFilesThatIncludeEachOtherEndAtTheFirstRepeatedFile() {
    PhpRoutes routes =
        new PhpRoutes(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "a/router.php",
                    """
                    <?php
                    return ['routes' => [
                      'one' => [
                        'options' => ['route' => '/one'],
                        'child_routes' => ['b' => include 'router.b.php'],
                      ],
                    ]];
                    """,
                    "a/router.b.php",
                    """
                    <?php
                    return [
                      'options' => ['route' => '/b'],
                      'child_routes' => ['c' => include 'router.php'],
                    ];
                    """)));

    assertThat(routes.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactly("#operation:php:ANY /b/one", "#operation:php:ANY /b/one/b");
  }

  @Nested
  class Attributes {

    @Test
    void attributeRouteUnderClassPrefixKeepsItsMethods() {
      PhpRoutes routes =
          new PhpRoutes(
              new TreeSitterQueries(),
              new TreeMap<>(
                  Map.of(
                      "C.php",
                      """
                      <?php
                      #[Route('/api')]
                      class C {
                          #[Route('/orders', methods: ['GET'])]
                          public function list() {}
                      }
                      """)));

      assertThat(routes.facts().nodes())
          .extracting(node -> node.id().value())
          .containsExactly("#operation:php:GET /api/orders");

      assertThat(routes.facts().nodes())
          .allSatisfy(node -> assertThat(node.fields()).doesNotContainKey("unresolved"));
    }

    @Test
    void attributeRouteUnderNonLiteralClassPrefixIsMarkedUnresolved() {
      PhpRoutes routes =
          new PhpRoutes(
              new TreeSitterQueries(),
              new TreeMap<>(
                  Map.of(
                      "C.php",
                      """
                      <?php
                      #[Route(self::PREFIX)]
                      class C {
                          #[Route('/orders')]
                          public function list() {}
                      }
                      """)));

      assertThat(routes.facts().nodes())
          .singleElement()
          .satisfies(node -> assertThat(node.fields()).containsEntry("unresolved", "true"));
    }

    @Test
    void attributeRouteWithoutClassPrefixIsResolved() {
      PhpRoutes routes =
          new PhpRoutes(
              new TreeSitterQueries(),
              new TreeMap<>(
                  Map.of(
                      "C.php",
                      """
                      <?php
                      class C {
                          #[Route('/orders')]
                          public function list() {}
                      }
                      """)));

      assertThat(routes.facts().nodes())
          .singleElement()
          .satisfies(node -> assertThat(node.fields()).doesNotContainKey("unresolved"));
    }

    @Test
    void attributeRouteWithNonLiteralMethodPathIsMarkedUnresolved() {
      PhpRoutes routes =
          new PhpRoutes(
              new TreeSitterQueries(),
              new TreeMap<>(
                  Map.of(
                      "C.php",
                      """
                      <?php
                      class C {
                          #[Route(self::PATH)]
                          public function list() {}
                      }
                      """)));

      assertThat(routes.facts().nodes())
          .singleElement()
          .satisfies(node -> assertThat(node.fields()).containsEntry("unresolved", "true"));
    }
  }
}
