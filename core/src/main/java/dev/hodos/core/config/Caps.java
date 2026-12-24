package dev.hodos.core.config;

public record Caps(
    int summaryChars,
    int flatIndexTokens,
    TokenCaps tokens,
    int routeCapabilities,
    int routeRequirements,
    int denseNodes) {}
