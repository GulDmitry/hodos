package dev.hodos.core.org.render;

import dev.hodos.core.config.Configuration;

/**
 * The budgets a generated page and index obey, each read from its one home in the configuration.
 */
public record Limits(int pageLines, int nodeChars, int flatIndexTokens, int fanOut) {

  public static Limits of(Configuration configuration) {
    return new Limits(
        configuration.budgets().pageLines(),
        configuration.budgets().nodeChars(),
        configuration.caps().flatIndexTokens(),
        configuration.reach().navigability().fanOut());
  }
}
