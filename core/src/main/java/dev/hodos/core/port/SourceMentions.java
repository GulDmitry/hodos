package dev.hodos.core.port;

import dev.hodos.core.graph.Span;
import java.util.List;

/**
 * The ids the source roots name, each found by a pattern of the profile's {@code code-mentions}. A
 * tree with no source root or a profile with no code mention names none.
 */
@FunctionalInterface
public interface SourceMentions {

  List<SourceMention> found();

  /**
   * One id found in code: its namespace, empty when the pattern names none, its line and the simple
   * name of the type holding it.
   */
  record SourceMention(String id, String namespace, Span span, String type) {}
}
