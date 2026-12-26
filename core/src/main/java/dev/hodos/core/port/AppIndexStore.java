package dev.hodos.core.port;

import dev.hodos.core.appindex.AppIndex;
import java.util.Optional;

/**
 * Where a tree's app index is kept. A tree with none reads as empty and a stored file that is no
 * app index throws {@code UnreadableAppIndex}; writing the same app index gives the same bytes.
 */
public interface AppIndexStore {

  Optional<AppIndex> read();

  void write(AppIndex index);
}
