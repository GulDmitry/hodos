package dev.hodos.core.port;

import dev.hodos.core.model.Document;
import java.util.List;

/**
 * The documents a run reads, and what else the tree holds.
 *
 * <p>Every path is relative to the tree's root and uses {@code /}; one starting with {@code ../}
 * names a file outside it.
 */
public interface SpecTree {

  List<Document> documents();

  boolean holds(String path);
}
