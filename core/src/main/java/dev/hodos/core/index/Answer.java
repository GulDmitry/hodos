package dev.hodos.core.index;

import java.util.Optional;

public record Answer(String text, Optional<String> refusal) {

  public static Answer of(String text) {
    return new Answer(text, Optional.empty());
  }

  public static Answer refused(String reason) {
    return new Answer("", Optional.of(reason));
  }
}
