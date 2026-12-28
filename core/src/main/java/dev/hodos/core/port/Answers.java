package dev.hodos.core.port;

import java.util.Optional;

/**
 * Model answers kept between runs, each under the key of everything it was asked. A read returns
 * the turn written under that key, or nothing when none is kept whole; a write replaces the one
 * under its key. Nothing is ever dropped: a kept answer is as old as the run that made it.
 */
public interface Answers {

  Optional<Turn> read(String key);

  void write(String key, Turn turn);
}
