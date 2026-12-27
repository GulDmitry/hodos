package dev.hodos.core.config;

import java.util.OptionalDouble;

public record Spending(
    OptionalDouble inputPrice,
    OptionalDouble outputPrice,
    OptionalDouble callCeiling,
    OptionalDouble runCeiling,
    OptionalDouble cacheWriteWeight,
    OptionalDouble cacheReadWeight) {

  private static final double MILLION = 1_000_000;

  public Spending(
      OptionalDouble inputPrice,
      OptionalDouble outputPrice,
      OptionalDouble callCeiling,
      OptionalDouble runCeiling) {
    this(
        inputPrice,
        outputPrice,
        callCeiling,
        runCeiling,
        OptionalDouble.empty(),
        OptionalDouble.empty());
  }

  public OptionalDouble cost(int inputTokens, int outputTokens) {
    return cost(inputTokens, outputTokens, 0, 0);
  }

  public OptionalDouble cost(int inputTokens, int outputTokens, int cacheWritten, int cacheRead) {
    return inputPrice.isPresent() && outputPrice.isPresent()
        ? OptionalDouble.of(
            (billed(inputTokens, cacheWritten, cacheRead) * inputPrice.getAsDouble()
                    + outputTokens * outputPrice.getAsDouble())
                / MILLION)
        : OptionalDouble.empty();
  }

  public double billed(int inputTokens, int cacheWritten, int cacheRead) {
    return inputTokens
        + cacheWritten * cacheWriteWeight.orElse(1)
        + cacheRead * cacheReadWeight.orElse(1);
  }
}
