package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SmellsGateTest {

  private final SmellsGate gate =
      new SmellsGate(
          new TreeMap<>(
              Map.of(
                  "vague word", List.of("quickly"),
                  "escape clause", List.of("if possible"))));

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "The refund is paid Quickly. | vague word `quickly`",
        "The refund is paid at once if possible. | escape clause `if possible`"
      })
  void aVagueWordOrAnEscapeClauseInARequirementIsAnAdvisoryFinding(String prose, String smell) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("specs/pay.md")
                .node(
                    CanonicalId.declared("specs/pay.md", "R1"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/pay.md", 3, 8))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(
                "specs/pay.md",
                new DocumentTree(
                    "specs/pay.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(new Text(prose, new Span("specs/pay.md", 4, 4))),
                            new Span("specs/pay.md", 4, 4))))),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "smells",
                "specs/pay.md",
                4,
                smell + " in `" + CanonicalId.declared("specs/pay.md", "R1").value() + "`",
                true));
  }

  @Test
  void aSmellWordInAScenarioOrACodeSpanIsNotReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("specs/pay.md")
                .node(
                    CanonicalId.declared("specs/pay.md", "R1"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/pay.md", 3, 8))
                .node(
                    CanonicalId.declared("specs/pay.md", "R1/S1"),
                    NodeKind.SCENARIO,
                    new Span("specs/pay.md", 6, 8))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT, NodeKind.SCENARIO),
            Map.of(
                "specs/pay.md",
                new DocumentTree(
                    "specs/pay.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(
                                new Text("The flag ", new Span("specs/pay.md", 4, 4)),
                                new Code("quickly", new Span("specs/pay.md", 4, 4))),
                            new Span("specs/pay.md", 4, 4)),
                        new Passage(
                            List.of(
                                new Text(
                                    "THEN it is paid quickly", new Span("specs/pay.md", 7, 7))),
                            new Span("specs/pay.md", 7, 7))))),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }
}
