package dev.hodos.adapter.treesitter;

import dev.hodos.core.graph.Span;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

final class Within {

  private Within() {}

  static boolean contains(Span outer, Span inner) {
    return outer.file().equals(inner.file())
        && outer.firstLine() <= inner.firstLine()
        && inner.lastLine() <= outer.lastLine();
  }

  static <T> Optional<T> innermost(List<T> candidates, Function<T, Span> span, Span inner) {
    return candidates.stream()
        .filter(each -> contains(span.apply(each), inner))
        .min(
            Comparator.comparingInt(
                each -> span.apply(each).lastLine() - span.apply(each).firstLine()));
  }
}
