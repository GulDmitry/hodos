package dev.hodos.core.index;

import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Inline;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.BitSet;
import java.util.List;
import java.util.stream.Stream;

final class NodeProse {

  private NodeProse() {}

  static Prose between(DocumentTree document, int after, int last) {
    StringBuilder text = new StringBuilder();
    BitSet code = new BitSet();
    BitSet link = new BitSet();
    document.blocks().stream()
        .filter(block -> block.span().firstLine() > after && block.span().firstLine() <= last)
        .flatMap(NodeProse::passages)
        .forEach(passage -> {
          text.append(' ');
          append(passage.inlines(), false, text, code, link);
        });
    return Prose.of(text.toString(), code, link);
  }

  private static Stream<Passage> passages(Block block) {
    return switch (block) {
      case Passage passage -> Stream.of(passage);
      case ListItem item -> item.blocks().stream().flatMap(NodeProse::passages);
      case null, default -> Stream.empty();
    };
  }

  private static void append(
      List<Inline> inlines, boolean inLink, StringBuilder text, BitSet code, BitSet link) {
    for (Inline inline : inlines) {
      int from = text.length();
      switch (inline) {
        case Text written -> text.append(written.text());
        case Code span -> {
          text.append('`').append(span.text()).append('`');
          code.set(from, text.length());
        }
        case Link linked -> append(linked.inlines(), true, text, code, link);
        case null -> {}
      }
      if (inLink) {
        link.set(from, text.length());
      }
    }
  }
}
