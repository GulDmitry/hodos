package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class AngularFactsTest {

  @Test
  void childRouteIsJoinedAndKeepsItsGuard() {
    AngularFacts facts =
        new AngularFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "app/app.routes.ts",
                    """
                    export const routes: Routes = [
                      {
                        path: 'orders',
                        canActivate: [AuthGuard],
                        children: [
                          {
                            path: ':id',
                            canActivate: [RoleGuard],
                          },
                        ],
                      },
                    ];
                    """)));

    assertThat(facts.facts().nodes())
        .filteredOn(node -> node.id().value().startsWith("#screen"))
        .extracting(node -> node.id().value(), node -> node.fields().get("guard"))
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple("#screen:angular:/orders", "AuthGuard"),
            org.assertj.core.groups.Tuple.tuple(
                "#screen:angular:/orders/:id", "AuthGuard,RoleGuard"));
  }

  @Test
  void routePathGivenByAnImportedConstantIsResolved() {
    AngularFacts facts =
        new AngularFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "app/paths.ts",
                    "export const PATHS = { orders: 'orders' } as const;\n",
                    "app/app.routes.ts",
                    """
                    import { PATHS } from './paths';
                    export const routes: Routes = [
                      {
                        path: PATHS.orders,
                      },
                    ];
                    """)));

    assertThat(facts.facts().nodes())
        .singleElement()
        .satisfies(node -> {
          assertThat(node.id().value()).isEqualTo("#screen:angular:/orders");
          assertThat(node.fields()).doesNotContainKey("unresolved");
        });
  }

  @Test
  void lazyRouteLeadsToItsModulesRoutes() {
    AngularFacts facts =
        new AngularFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "app/app.routes.ts",
                    """
                    export const routes: Routes = [
                      {
                        path: 'lazy',
                        loadChildren: () => import('./lazy/lazy.routes').then(m => m.LAZY_ROUTES),
                      },
                    ];
                    """,
                    "app/lazy/lazy.routes.ts",
                    """
                    export const LAZY_ROUTES: Routes = [
                      {
                        path: 'inner',
                      },
                    ];
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactly("#screen:angular:/lazy", "#screen:angular:/lazy/inner");
    assertThat(facts.facts().nodes().getFirst().fields())
        .containsEntry("lazy", "app/lazy/lazy.routes.ts");
  }

  @Test
  void routesWithUnresolvedPathsAreNoScreens() {
    AngularFacts facts =
        new AngularFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "app/app.routes.ts",
                    """
                    export const routes: Routes = [
                      { path: UNKNOWN_ONE },
                      { path: UNKNOWN_TWO },
                    ];
                    """)));

    assertThat(facts.facts().nodes()).isEmpty();
  }

  @Test
  void lazyModuleChildRouteWithEmptyPathHasTheScreenIdOfItsParentPath() {
    AngularFacts facts =
        new AngularFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "app/app.routes.ts",
                    """
                    export const routes: Routes = [
                      {
                        path: 'lazy',
                        loadChildren: () => import('./lazy/lazy.routes').then(m => m.LAZY_ROUTES),
                      },
                    ];
                    """,
                    "app/lazy/lazy.routes.ts",
                    """
                    export const LAZY_ROUTES: Routes = [
                      {
                        path: '',
                      },
                    ];
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactly("#screen:angular:/lazy");
  }

  @Test
  void routesOfTwoFilesWithPathsNoConstantResolvesAreNoScreens() {
    AngularFacts facts =
        new AngularFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "a/a.routes.ts",
                    "export const routes: Routes = [\n  { path: A_PATH },\n];\n",
                    "b/b.routes.ts",
                    "export const routes: Routes = [\n  { path: B_PATH },\n];\n")));

    assertThat(facts.facts().nodes()).isEmpty();
  }

  @Test
  void routeShapedObjectInASpecFileIsNoScreen() {
    AngularFacts facts =
        new AngularFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "app/orders.component.spec.ts",
                    "const route = { path: 'orders' };\n",
                    "app/app.routes.ts",
                    "export const routes: Routes = [\n  { path: 'home' },\n];\n")));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactly("#screen:angular:/home");
  }

  @Test
  void redirectOnlyRouteIsNoScreen() {
    AngularFacts facts =
        new AngularFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "app/app.routes.ts",
                    """
                    export const routes: Routes = [
                      { path: '', redirectTo: 'home', pathMatch: 'full' },
                      { path: 'home', component: HomeComponent },
                    ];
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactly("#screen:angular:/home");
  }
}
