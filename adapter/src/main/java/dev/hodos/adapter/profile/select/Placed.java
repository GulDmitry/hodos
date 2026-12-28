package dev.hodos.adapter.profile.select;

import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Plain;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

public record Placed(Block block, List<Heading> above) {

  public Placed {
    above = List.copyOf(above);
  }

  public static List<Placed> of(DocumentTree tree) {
    Deque<Heading> open = new ArrayDeque<>();
    List<Placed> placed = new ArrayList<>();
    for (Block block : tree.blocks()) {
      if (block instanceof Heading heading) {
        while (!open.isEmpty() && open.peekLast().level() >= heading.level()) {
          open.removeLast();
        }
        placed.add(new Placed(block, new ArrayList<>(open)));
        open.addLast(heading);
      } else {
        placed.add(new Placed(block, new ArrayList<>(open)));
      }
    }
    return placed;
  }

  static int sectionEnd(List<Placed> placed, Heading heading) {
    int last = heading.span().lastLine();
    boolean inside = false;
    for (Placed next : placed) {
      if (next.block().equals(heading)) {
        inside = true;
      } else if (inside) {
        if (next.block() instanceof Heading following && following.level() <= heading.level()) {
          break;
        }
        last = next.block().span().lastLine();
      }
    }
    return last;
  }

  boolean under(Optional<String> heading) {
    return heading.isEmpty()
        || above.stream().anyMatch(each -> Plain.text(each.inlines()).equals(heading.get()));
  }

  Optional<Heading> nearest() {
    return above.isEmpty() ? Optional.empty() : Optional.of(above.getLast());
  }
}
