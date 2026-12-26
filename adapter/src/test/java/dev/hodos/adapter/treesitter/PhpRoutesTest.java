package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.TreeMap;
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
  }

  @Test
  void routeKeyedByAClassConstantIsMarkedUnresolved() {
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
  void attributeRouteUnderAClassPrefixKeepsItsMethods() {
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
  }

  @Test
  void childRoutesOfARouteFileReturningItsParentKeepTheParentPath() {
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
}
