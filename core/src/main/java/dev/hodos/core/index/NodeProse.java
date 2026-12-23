package dev.hodos.core.index;

import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Inline;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class NodeProse {

  private NodeProse() {}

  static String between(DocumentTree document, int after, int last) {
    return document.blocks().stream()
        .filter(block -> block.span().firstLine() > after && block.span().firstLine() <= last)
        .flatMap(NodeProse::passages)
        .map(passage -> text(passage.inlines()))
        .collect(Collectors.joining(" "))
        .replaceAll("\\s+", " ")
        .strip();
  }

  private static Stream<Passage> passages(Block block) {
    return switch (block) {
      case Passage passage -> Stream.of(passage);
      case ListItem item -> item.blocks().stream().flatMap(NodeProse::passages);
      case null, default -> Stream.empty();
    };
  }

  private static String text(List<Inline> inlines) {
    return inlines.stream()
        .map(inline ->
            switch (inline) {
              case Text written -> written.text();
              case Code code -> "`" + code.text() + "`";
              case Link link -> text(link.inlines());
              case null -> "";
            })
        .collect(Collectors.joining());
  }
}
