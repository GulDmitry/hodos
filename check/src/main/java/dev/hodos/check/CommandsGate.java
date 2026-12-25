package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.BuildTargets;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Prose;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class CommandsGate implements Gate {

  private static final String ID = "commands";
  private static final Set<String> SHELLS = Set.of("sh", "bash", "shell", "zsh", "console");

  private final BuildTargets targets;

  public CommandsGate(BuildTargets targets) {
    this.targets = targets;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (!targets.holdsBuildFile()) {
      return new GateResult(
          List.of(), List.of("the tree holds no build file, so no cited command was checked"));
    }
    return GateResult.of(
        tree.graph().nodes().stream()
            .filter(node -> node.kind() == NodeKind.DOCUMENT)
            .flatMap(node -> tree.document(node.span().file()).stream())
            .flatMap(document ->
                Stream.concat(
                    spans(document.file(), document.blocks()),
                    document.blocks().stream().flatMap(block -> fenced(document.file(), block))))
            .flatMap(this::missing)
            .distinct()
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static Stream<Cited> spans(String file, List<Block> blocks) {
    return blocks.stream()
        .flatMap(Prose::of)
        .flatMap(List::stream)
        .filter(Code.class::isInstance)
        .map(Code.class::cast)
        .map(code -> new Cited(file, code.span().firstLine(), code.text()));
  }

  private static Stream<Cited> fenced(String file, Block block) {
    return switch (block) {
      case ListItem item -> item.blocks().stream().flatMap(each -> fenced(file, each));
      case FencedBlock fence when SHELLS.contains(fence.info().strip()) -> {
        List<String> lines = fence.text().lines().toList();
        yield IntStream.range(0, lines.size())
            .mapToObj(
                index -> new Cited(file, fence.span().firstLine() + 1 + index, lines.get(index)));
      }
      default -> Stream.empty();
    };
  }

  private Stream<Finding> missing(Cited cited) {
    return targets.named(cited.line()).stream()
        .filter(target -> !target.declared())
        .filter(target -> !target.name().contains("<"))
        .map(target ->
            new Finding(
                ID,
                cited.file(),
                cited.number(),
                "command target `" + target.name() + "` is declared by no build file"));
  }

  private record Cited(String file, int number, String line) {}
}
