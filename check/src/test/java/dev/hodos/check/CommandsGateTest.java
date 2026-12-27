package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CommandsGateTest {

  private final CommandsGate gate =
      new CommandsGate(new FakeBuildTargets(true, "make", Set.of("build")));

  @Test
  void aCitedTargetNoBuildFileDeclaresIsReportedWithItsFileLineAndTarget() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("README.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "README.md",
                new DocumentTree(
                    "README.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(
                                new Text("Run ", new Span("README.md", 4, 4)),
                                new Code("make build publish", new Span("README.md", 4, 4))),
                            new Span("README.md", 4, 4))))),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "commands",
                "README.md",
                4,
                "command target `publish` is declared by no build file"));
  }

  @Test
  void aLineOfNoKnownRunnerIsNotReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("README.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "README.md",
                new DocumentTree(
                    "README.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(new Code("cargo publish", new Span("README.md", 2, 2))),
                            new Span("README.md", 2, 2))))),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void aTargetHoldingThePlaceholderIsNotReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("README.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "README.md",
                new DocumentTree(
                    "README.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(new Code("make <target>", new Span("README.md", 2, 2))),
                            new Span("README.md", 2, 2))))),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void aCommandInTheFencedShellBlockIsRead() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("README.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "README.md",
                new DocumentTree(
                    "README.md",
                    Optional.empty(),
                    List.of(
                        new ListItem(
                            List.of(
                                new FencedBlock(
                                    "sh",
                                    "make build\nmake deploy\n",
                                    new Span("README.md", 6, 9))),
                            new Span("README.md", 6, 9)),
                        new FencedBlock("text", "make lint\n", new Span("README.md", 11, 13))))),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "commands",
                "README.md",
                8,
                "command target `deploy` is declared by no build file"));
  }

  @Test
  void aTreeWithNoBuildFileGivesOneNotice() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("README.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(),
            Map.of());

    GateResult result = new CommandsGate(new FakeBuildTargets(false, "make", Set.of())).run(tree);

    assertThat(result.findings()).isEmpty();
    assertThat(result.notices()).hasSize(1);
  }

  @Test
  void theGateIsNamedCommands() {
    assertThat(gate.id()).isEqualTo("commands");
  }
}
