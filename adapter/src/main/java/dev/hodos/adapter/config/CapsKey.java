package dev.hodos.adapter.config;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import dev.hodos.core.config.Caps;
import dev.hodos.core.config.TokenCaps;
import java.nio.file.Path;
import org.jspecify.annotations.Nullable;

record CapsKey(
    @Nullable Integer summaryChars,
    @Nullable Integer flatIndexTokens,
    @JsonUnwrapped TokenKeys tokens,
    @Nullable Integer routeCapabilities,
    @Nullable Integer routeRequirements,
    @Nullable Integer denseNodes) {

  static final CapsKey NONE =
      new CapsKey(null, null, new TokenKeys(null, null, null, null, null), null, null, null);

  private static final Caps DEFAULTS =
      new Caps(200, 8000, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10);

  Caps read(Path file) {
    return new Caps(
        ConfigurationReader.budget(
            summaryChars, DEFAULTS.summaryChars(), "caps.summary-chars", file),
        ConfigurationReader.budget(
            flatIndexTokens, DEFAULTS.flatIndexTokens(), "caps.flat-index-tokens", file),
        tokens.read(DEFAULTS.tokens(), file),
        ConfigurationReader.budget(
            routeCapabilities, DEFAULTS.routeCapabilities(), "caps.route-capabilities", file),
        ConfigurationReader.budget(
            routeRequirements, DEFAULTS.routeRequirements(), "caps.route-requirements", file),
        ConfigurationReader.budget(denseNodes, DEFAULTS.denseNodes(), "caps.dense-nodes", file));
  }

  record TokenKeys(
      @Nullable Integer indexTokens,
      @Nullable Integer routeTokens,
      @Nullable Integer searchTokens,
      @Nullable Integer openTokens,
      @Nullable Integer neighboursTokens) {

    TokenCaps read(TokenCaps defaults, Path file) {
      return new TokenCaps(
          ConfigurationReader.budget(indexTokens, defaults.index(), "caps.index-tokens", file),
          ConfigurationReader.budget(routeTokens, defaults.route(), "caps.route-tokens", file),
          ConfigurationReader.budget(searchTokens, defaults.search(), "caps.search-tokens", file),
          ConfigurationReader.budget(openTokens, defaults.open(), "caps.open-tokens", file),
          ConfigurationReader.budget(
              neighboursTokens, defaults.neighbours(), "caps.neighbours-tokens", file));
    }
  }
}
