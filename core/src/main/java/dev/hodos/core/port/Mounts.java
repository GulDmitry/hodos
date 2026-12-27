package dev.hodos.core.port;

import dev.hodos.core.org.Mount;
import java.util.List;

/** The code repositories mounted beside the store, each with the remote its checkout names. */
@FunctionalInterface
public interface Mounts {

  List<Mount> mounted();
}
