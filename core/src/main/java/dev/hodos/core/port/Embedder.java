package dev.hodos.core.port;

import java.util.List;

/**
 * One embedding model, reached through the driver the configuration names. Given a text, it returns
 * that text's vector. A model that cannot answer throws a {@link
 * dev.hodos.core.port.ModelException} naming the cause, never a credential.
 */
@FunctionalInterface
public interface Embedder {

  List<Double> embed(String text);
}
