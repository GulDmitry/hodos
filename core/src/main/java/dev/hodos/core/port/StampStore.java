package dev.hodos.core.port;

import dev.hodos.core.finding.Stamp;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * The review stamps of a tree. A tree never stamped reads as none at all, not as an empty list;
 * writing the same stamps in any order gives the same stored bytes.
 */
public interface StampStore {

  Optional<List<Stamp>> read();

  void write(Collection<Stamp> stamps);
}
