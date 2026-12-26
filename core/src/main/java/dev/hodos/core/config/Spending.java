package dev.hodos.core.config;

import dev.hodos.core.nav.Usage;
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
    return cost(new Usage(inputTokens, outputTokens));
  }

  public OptionalDouble cost(Usage usage) {
    return inputPrice.isPresent() && outputPrice.isPresent()
        ? OptionalDouble.of(
            (billed(usage) * inputPrice.getAsDouble()
                    + usage.outputTokens() * outputPrice.getAsDouble())
                / MILLION)
        : OptionalDouble.empty();
  }

  public double billed(Usage usage) {
    return usage.inputTokens()
        + usage.cacheWritten() * cacheWriteWeight.orElse(1)
        + usage.cacheRead() * cacheReadWeight.orElse(1);
  }
}
