package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.FakeSpecFormat;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrgNoticesTest {

  private final TestLimitsBuilder limits = new TestLimitsBuilder();

  @Test
  void factsOfNoContextAreSaidInOneNotice() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .fact("stray", NodeKind.ENTITY, "Ghost")
            .build();

    assertThat(
            new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
                .generate(graph)
                .notices())
        .containsExactly("1 facts belong to no context and are on no page");
  }

  @Test
  void diagnosticOfTheReferencesIsOneNoticeWithItsCodeAndSubject() {
    Fragment references =
        new Fragment(
            List.of(),
            List.of(),
            List.of(new Diagnostic("unowned-container", "#container:Shop/Api", List.of())));

    assertThat(
            new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
                .generate(TestOrgGraphs.shop("An order."), references)
                .notices())
        .containsExactly("unowned-container: #container:Shop/Api");
  }

  @Test
  void sourceThatDoesNotParseIsOneNoticeNamingItsFirstLineWhateverTheOtherDiagnostics() {
    Span at = new Span("shop/Order.src", 7, 9);
    Graph read = TestOrgGraphs.shop("An order.");
    Graph graph =
        new Graph(
            read.nodes(),
            read.edges(),
            List.of(
                new Diagnostic(Diagnostic.UNPARSED_SOURCE, "shop/Order.src", List.of(at)),
                new Diagnostic(Diagnostic.UNPARSED_SOURCE, "shop/Order.src", List.of(at)),
                new Diagnostic("unresolved-reference", "shop/Other.src", List.of(at))));

    assertThat(
            new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
                .generate(graph)
                .notices())
        .containsExactly("unparsed-source: shop/Order.src:7 does not parse");
  }

  @Test
  void topIndexOverItsFanOutBudgetIsOneNotice() {
    Graph graph = TestOrgGraphs.contexts("Alpha", "Beta");

    assertThat(
            new OrgPages(new Limits(200, 400, 1000, 1), new FakeSpecFormat("### Requirement:"))
                .generate(graph)
                .notices())
        .containsExactly("the top index links 2 stores, past its fan-out budget of 1");
  }
}
