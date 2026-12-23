package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.SourceCode;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class SymbolsGateTest {

  @Test
  void classNoSourceRootHoldsNamesRequirementAndSymbol() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("check#requirement:links"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/check/spec.md", 3, 6))
                .node(
                    new CanonicalId("check#requirement:links/a-link"),
                    NodeKind.SCENARIO,
                    new Span("specs/check/spec.md", 4, 5))
                .node(
                    new CanonicalId("other#requirement:other"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/other/spec.md", 1, 9))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(
                "specs/check/spec.md",
                new DocumentTree(
                    "specs/check/spec.md",
                    Optional.empty(),
                    List.of(
                        new Heading(
                            1,
                            List.of(
                                new Text(
                                    "check Specification", new Span("specs/check/spec.md", 1, 1))),
                            new Span("specs/check/spec.md", 1, 1)),
                        new Passage(
                            List.of(new Code("GateResult", new Span("specs/check/spec.md", 2, 2))),
                            new Span("specs/check/spec.md", 2, 2)),
                        new Heading(
                            3,
                            List.of(
                                new Text(
                                    "Requirement: Links", new Span("specs/check/spec.md", 3, 3))),
                            new Span("specs/check/spec.md", 3, 3)),
                        new Passage(
                            List.of(new Code("ExampleGate", new Span("specs/check/spec.md", 4, 4))),
                            new Span("specs/check/spec.md", 4, 4)),
                        new FencedBlock(
                            "java", "OldGate gate;", new Span("specs/check/spec.md", 5, 5)),
                        new Passage(
                            List.of(
                                new Text("Run by ", new Span("specs/check/spec.md", 6, 6)),
                                new Code("LinksGate", new Span("specs/check/spec.md", 6, 6)),
                                new Code("Gate", new Span("specs/check/spec.md", 6, 6))),
                            new Span("specs/check/spec.md", 6, 6))))),
            Map.of());
    SymbolsGate gate =
        new SymbolsGate(
            new SourceCode(List.of("src/main/java"), new TreeMap<>(), new TreeMap<>()),
            new FakeSymbols(
                Set.of("GateResult", "LinksGate", "Gate", "ExampleGate"),
                Set.of("Gate"),
                Set.of()));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "symbols",
                "specs/check/spec.md",
                6,
                "symbol `LinksGate` of `check#requirement:links` is declared in no source root"));
  }

  @Test
  void backtickedCommandOrPathGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("check#requirement:links"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/check/spec.md", 3, 4))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(
                "specs/check/spec.md",
                new DocumentTree(
                    "specs/check/spec.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(
                                new Code(
                                    "hodos check links", new Span("specs/check/spec.md", 4, 4)),
                                new Code("docs/README.md", new Span("specs/check/spec.md", 4, 4)),
                                new Code("Class", new Span("specs/check/spec.md", 4, 4))),
                            new Span("specs/check/spec.md", 4, 4))))),
            Map.of());
    SymbolsGate gate =
        new SymbolsGate(
            new SourceCode(
                List.of("src/main/java"),
                new TreeMap<>(),
                new TreeMap<>(Map.of("Class", "a commit trailer's name"))),
            new FakeSymbols(Set.of("Class"), Set.of(), Set.of()));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void governsGlobMatchingNoFileNamesCapabilityAndGlob() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("nav#requirement:nav"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/nav/spec.md", 3, 3))
                .node(
                    new CanonicalId("check#capability:check"),
                    NodeKind.CAPABILITY,
                    new Span("specs/check/spec.md", 1, 1))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.CAPABILITY),
            Map.of(),
            Map.of());
    SymbolsGate gate =
        new SymbolsGate(
            new SourceCode(
                List.of("src/main/java"),
                new TreeMap<>(
                    Map.of("check", List.of("check/src/**", "gone/**"), "nav", List.of("nav/**"))),
                new TreeMap<>()),
            new FakeSymbols(Set.of(), Set.of(), Set.of("check/src/**")));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "symbols", "hodos.yml", 1, "glob `nav/**` of capability `nav` matches no file"),
            new Finding(
                "symbols",
                "specs/check/spec.md",
                1,
                "glob `gone/**` of capability `check` matches no file"));
  }

  @Test
  void theGateIsNamedSymbols() {
    SymbolsGate gate =
        new SymbolsGate(
            new SourceCode(List.of(), new TreeMap<>(), new TreeMap<>()),
            new FakeSymbols(Set.of(), Set.of(), Set.of()));

    assertThat(gate.id()).isEqualTo("symbols");
  }
}
