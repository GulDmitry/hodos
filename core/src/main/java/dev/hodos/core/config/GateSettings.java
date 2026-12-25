package dev.hodos.core.config;

public record GateSettings(
    Navigation nav,
    Wording wording,
    Commands commands,
    Drift drift,
    AppIndexSettings appIndex,
    OrgSettings org) {}
