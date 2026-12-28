package dev.hodos.core.port;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import java.util.Optional;
import java.util.Set;

/**
 * The facts of one layer beside the specification, as that layer's own parser reads its artefacts:
 * nodes with their spans, and a {@code parse-error} diagnostic naming each artefact it could not
 * read, never a judgement; any diagnostic stops the run. {@link #kinds()} is empty when no artefact
 * of the layer is configured. A word in the layer's own notation, as {@code GET /orders} for an API
 * operation, names the node it would be, whether or not an artefact holds it; any other word names
 * none. A notation with no syntax of its own, as a channel address, names only what an artefact
 * holds.
 */
public interface LayerSource {

  Set<NodeKind> kinds();

  Graph facts();

  Optional<CanonicalId> named(String word);
}
