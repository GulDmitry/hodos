package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;

/** Written text; a line an HTML {@code <br>} or a Markdown hard line break ends, ends in U+2028. */
public record Text(String text, Span span) implements Inline {

  public static final String LINE_END = "\u2028";
}
