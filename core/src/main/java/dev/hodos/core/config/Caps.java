package dev.hodos.core.config;

public record Caps(
    int summaryChars,
    int flatIndexTokens,
    TokenCaps tokens,
    int routeCapabilities,
    int routeRequirements,
    int denseNodes) {

  public Caps routeRequirementsAt(int most) {
    return new Caps(summaryChars, flatIndexTokens, tokens, routeCapabilities, most, denseNodes);
  }

  public Caps everyVerbAt(int cap) {
    return new Caps(
        summaryChars,
        flatIndexTokens,
        new TokenCaps(cap, cap, cap, cap, cap),
        routeCapabilities,
        routeRequirements,
        denseNodes);
  }
}
