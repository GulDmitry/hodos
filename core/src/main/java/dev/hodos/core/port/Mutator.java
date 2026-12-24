package dev.hodos.core.port;

import dev.hodos.core.tree.DocumentTree;
import java.util.Optional;

/**
 * Rewrites a page's text in its format, so a defect injected in memory reads as if written.
 *
 * <p>A link is named by its destination as the graph's edge holds it in {@code reference}. Each
 * line method returns the line changed, or empty when the line holds no such link or title, so a
 * defect is injected only where the text shows it.
 */
public interface Mutator {

  /** The line with the link to {@code reference} pointing to {@code destination} instead. */
  Optional<String> relink(String line, String reference, String destination);

  /** The line with the text of the link to {@code reference} replaced by {@code text}. */
  Optional<String> retext(String line, String reference, String text);

  /** The line with the link to {@code reference} turned into its text alone. */
  Optional<String> unlink(String line, String reference);

  /** The line with the title {@code title}, as a heading or a table cell, renamed {@code now}. */
  Optional<String> retitle(String line, String title, String now);

  /** A page titled {@code title} whose last line holds its one link, to {@code reference}. */
  String page(String title, String reference);

  /** The neutral tree of a page's text, empty when the format reads none. */
  Optional<DocumentTree> document(String path, String text);
}
