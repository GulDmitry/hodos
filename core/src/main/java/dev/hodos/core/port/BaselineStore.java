package dev.hodos.core.port;

import dev.hodos.core.finding.FrozenFinding;
import java.util.List;

/**
 * The frozen findings of a tree. A tree with no baseline reads as an empty one; writing the same
 * findings in any order gives the same stored bytes.
 */
public interface BaselineStore {

  List<FrozenFinding> read();

  void write(List<FrozenFinding> findings);
}
