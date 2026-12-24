package dev.hodos.core.port;

import java.util.Optional;

/**
 * Pure results kept between runs of one tree. A key names everything its payload was derived from;
 * a read returns the payload written under that key, or nothing when none is kept whole. A run ends
 * with {@link #finish()}, after which nothing is read or written.
 */
public interface Cache {

  Optional<String> read(String key);

  void write(String key, String payload);

  void finish();
}
