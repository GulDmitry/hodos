package dev.hodos.core.nav;

public record Totals(
    long goldCases,
    double recall,
    double precision,
    double f1,
    long controls,
    double abstention,
    int tokensRead,
    int hops) {}
