package dev.hodos.core.config;

import java.util.OptionalDouble;

public record Spending(
    OptionalDouble inputPrice,
    OptionalDouble outputPrice,
    OptionalDouble callCeiling,
    OptionalDouble runCeiling) {

  private static final double MILLION = 1_000_000;

  public OptionalDouble cost(int inputTokens, int outputTokens) {
    return inputPrice.isPresent() && outputPrice.isPresent()
        ? OptionalDouble.of(
            (inputTokens * inputPrice.getAsDouble() + outputTokens * outputPrice.getAsDouble())
                / MILLION)
        : OptionalDouble.empty();
  }
}
