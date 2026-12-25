package dev.hodos.harness.seam;

import java.util.Optional;

public interface Room {
  // Why one more agent does not fit beside the running ones, empty when it does.
  Optional<String> refusal(int running);
}
