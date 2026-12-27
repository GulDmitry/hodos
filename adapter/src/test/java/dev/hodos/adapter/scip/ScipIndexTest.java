package dev.hodos.adapter.scip;

import static dev.hodos.adapter.scip.TestScipBuilder.definition;
import static dev.hodos.adapter.scip.TestScipBuilder.reference;
import static dev.hodos.adapter.scip.TestScipBuilder.unpackedReference;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Span;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScipIndexTest {

  private final String order = "scip-java maven acme orders 1.0 acme/Orders#place().";
  private final ScipIndex.Input api =
      new TestScipBuilder()
          .document("src/Orders.java", definition(order, 11), reference("local 3", 12))
          .input("api", "", "");

  @Test
  void referenceToAnotherMountsSymbolIsAnEdge() {
    ScipIndex.Input web =
        new TestScipBuilder()
            .document("src/Cart.java", reference(order, 41), reference(order, 7))
            .input("web", "", "");

    Fragment joined = ScipIndex.references(List.of(api, web));

    assertThat(joined.edges())
        .extracting(Edge::from, Edge::kind, Edge::to, Edge::span, Edge::reference)
        .containsExactly(
            tuple(
                new CanonicalId("#repository:web"),
                EdgeKind.DEPENDS_ON,
                new CanonicalId("#repository:api"),
                new Span("../web/src/Cart.java", 8, 8),
                order));
    assertThat(joined.diagnostics()).isEmpty();
  }

  @Test
  void localSymbolAndSymbolNoMountDefinesJoinNothing() {
    ScipIndex.Input web =
        new TestScipBuilder()
            .document(
                "src/Cart.java", reference("local 3", 1), reference("scip-java maven x y 1 z#", 2))
            .input("web", "", "");

    assertThat(ScipIndex.references(List.of(api, web)).edges()).isEmpty();
  }

  @Test
  void noIndexGivesOneNoticeAndNoEdge() {
    assertThat(ScipIndex.notices(List.of())).hasSize(1);
    assertThat(ScipIndex.notices(List.of(api))).isEmpty();
    assertThat(ScipIndex.references(List.of()).edges()).isEmpty();
    assertThat(ScipIndex.references(List.of()).diagnostics()).isEmpty();
  }

  @Test
  void indexOfAnotherCommitIsRefusedNamingBoth() {
    ScipIndex.Input web =
        new TestScipBuilder()
            .document("src/Cart.java", reference(order, 1))
            .input("web", "abc123", "def456");

    Fragment joined = ScipIndex.references(List.of(api, web));

    assertThat(joined.edges()).isEmpty();
    assertThat(joined.diagnostics())
        .extracting(Diagnostic::code, Diagnostic::spans)
        .containsExactly(tuple("parse-error", List.of(new Span("../web/index.scip", 1, 1))));
    assertThat(joined.diagnostics().getFirst().subject()).contains("abc123").contains("def456");
  }

  @Test
  void indexThatIsNotProtobufIsParseError() {
    ScipIndex.Input web =
        new ScipIndex.Input(
            "web",
            "../web",
            "../web/index.scip",
            com.google.protobuf.ByteString.copyFromUtf8("not an index"),
            "",
            "");

    assertThat(ScipIndex.references(List.of(web)).diagnostics())
        .extracting(Diagnostic::code)
        .containsExactly("parse-error");
  }

  @Test
  void localAndEmptySymbolsDefinedInOneMountJoinNothingWhenAnotherMountNamesThem() {
    ScipIndex.Input owner =
        new TestScipBuilder()
            .document("src/Orders.java", definition("local 3", 1), definition("", 2))
            .input("api", "", "");
    ScipIndex.Input web =
        new TestScipBuilder()
            .document("src/Cart.java", reference("local 3", 1), reference("", 2))
            .input("web", "", "");

    assertThat(ScipIndex.references(List.of(owner, web)).edges()).isEmpty();
  }

  @Test
  void edgesAreOrderedByTheDependentMountThenByTheMountItDependsOn() {
    String stored = "scip-java maven acme store 1.0 acme/Store#put().";
    ScipIndex.Input store =
        new TestScipBuilder()
            .document("src/Store.java", definition(stored, 1))
            .input("store", "", "");
    ScipIndex.Input web =
        new TestScipBuilder().document("src/Cart.java", reference(order, 3)).input("web", "", "");
    ScipIndex.Input app =
        new TestScipBuilder().document("src/Main.java", reference(stored, 3)).input("app", "", "");

    assertThat(ScipIndex.references(List.of(api, store, web, app)).edges())
        .extracting(Edge::from, Edge::to)
        .containsExactly(
            tuple(new CanonicalId("#repository:app"), new CanonicalId("#repository:store")),
            tuple(new CanonicalId("#repository:web"), new CanonicalId("#repository:api")));
  }

  @Test
  void twoReferencesOnOneLineKeepTheFirstOneRead() {
    String other = "scip-java maven acme orders 1.0 acme/Orders#cancel().";
    ScipIndex.Input owner =
        new TestScipBuilder()
            .document("src/Orders.java", definition(order, 1), definition(other, 2))
            .input("api", "", "");
    ScipIndex.Input web =
        new TestScipBuilder()
            .document("src/Cart.java", reference(order, 5), reference(other, 5))
            .input("web", "", "");

    assertThat(ScipIndex.references(List.of(owner, web)).edges())
        .extracting(Edge::reference)
        .containsExactly(order);
  }

  @Test
  void rangeWrittenAsSeparateNumbersGivesTheSameLineAsPackedOne() {
    ScipIndex.Input web =
        new TestScipBuilder()
            .document("src/Cart.java", unpackedReference(order, 41))
            .input("web", "", "");

    assertThat(ScipIndex.references(List.of(api, web)).edges())
        .extracting(Edge::span)
        .containsExactly(new Span("../web/src/Cart.java", 42, 42));
  }
}
