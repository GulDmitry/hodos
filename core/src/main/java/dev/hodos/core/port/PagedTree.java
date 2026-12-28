package dev.hodos.core.port;

import dev.hodos.core.graph.Declarations;
import dev.hodos.core.graph.PageDeclarations;
import java.util.List;

/**
 * A tree that reads a page alone: what a page declares, then the page resolved against a lookup of
 * every page's declarations. Its graph is the sum of its pages.
 */
public interface PagedTree extends SpecTree {

  /** The paths of the files the tree reads, sorted; none of them is opened. */
  List<String> paths();

  /** What the tree holds besides its pages that changes how a page reads, as a digest text. */
  String context();

  /** What one page declares; reads that page and the tree's manifests, no other page. */
  PageDeclarations declared(String path);

  /** One page resolved against {@code declarations}; reads that page and the tree's manifests. */
  SpecPage page(String path, Declarations declarations);
}
