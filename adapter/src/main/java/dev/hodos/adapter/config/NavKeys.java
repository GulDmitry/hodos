package dev.hodos.adapter.config;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.NavLimits;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Arm;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

record NavKeys(
    @Nullable Integer hopLimit,
    @Nullable Integer tokenLimit,
    @Nullable Integer timeLimit,
    @Nullable List<String> arms,
    @Nullable Integer seeds,
    @Nullable PriceKey price,
    @Nullable CeilingKey ceiling) {

  private static final NavLimits NAV = new NavLimits(12, 40_000, 600);
  private static final String ARMS = "nav.arms";

  NavLimits limits(Path file) {
    return new NavLimits(
        ConfigurationReader.budget(hopLimit, NAV.hops(), "nav.hop-limit", file),
        ConfigurationReader.budget(tokenLimit, NAV.tokens(), "nav.token-limit", file),
        ConfigurationReader.budget(timeLimit, NAV.seconds(), "nav.time-limit", file));
  }

  List<Arm> arms(Path file) {
    if (arms == null) {
      return List.of(Arm.ORACLE);
    }
    if (arms.isEmpty()) {
      throw new ConfigurationException(file + ": key `" + ARMS + "` names no arm");
    }
    List<Arm> named = arms.stream().map(arm -> arm(arm, file)).toList();
    if (named.stream().distinct().count() < named.size()) {
      throw new ConfigurationException(file + ": key `" + ARMS + "` names an arm twice");
    }
    return named;
  }

  int seeds(Path file) {
    return ConfigurationReader.budget(seeds, Navigation.SEEDS, "nav.seeds", file);
  }

  Spending spending(Path file) {
    PriceKey prices = price == null ? new PriceKey(null, null) : price;
    CeilingKey ceilings = ceiling == null ? new CeilingKey(null, null) : ceiling;
    return new Spending(
        positive(prices.input(), "nav.price.input", file),
        positive(prices.output(), "nav.price.output", file),
        positive(ceilings.call(), "nav.ceiling.call", file),
        positive(ceilings.run(), "nav.ceiling.run", file));
  }

  private static Arm arm(String name, Path file) {
    return Arrays.stream(Arm.values())
        .filter(arm -> arm.name().equalsIgnoreCase(name))
        .findFirst()
        .orElseThrow(() ->
            new ConfigurationException(
                file
                    + ": key `"
                    + ARMS
                    + "` names `"
                    + name
                    + "`, not one of: "
                    + Arrays.stream(Arm.values())
                        .map(arm -> arm.name().toLowerCase(Locale.ROOT))
                        .collect(Collectors.joining(", "))));
  }

  private static OptionalDouble positive(@Nullable Double value, String key, Path file) {
    if (value == null) {
      return OptionalDouble.empty();
    }
    if (value <= 0) {
      throw new ConfigurationException(file + ": key `" + key + "` holds no positive number");
    }
    return OptionalDouble.of(value);
  }

  private record PriceKey(@Nullable Double input, @Nullable Double output) {}

  private record CeilingKey(@Nullable Double call, @Nullable Double run) {}
}
