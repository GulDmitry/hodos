package dev.hodos.core.gate;

/**
 * A gate that must read the whole tree, and says why in {@link #reason()}: its finding relates
 * pages to one another.
 */
public interface TreeGate extends Gate {

  String reason();
}
