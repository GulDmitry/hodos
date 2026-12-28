package dev.hodos.core.config;

public record GateSettings(
    Navigation nav,
    Wording wording,
    Commands commands,
    Gating gating,
    AppIndexSettings appIndex,
    OrgSettings org) {}
