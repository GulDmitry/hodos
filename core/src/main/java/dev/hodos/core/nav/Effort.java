package dev.hodos.core.nav;

import java.util.OptionalInt;

public record Effort(
    int tokensRead,
    OptionalInt tokensToFirstGold,
    int hops,
    double goldShare,
    int wrongToolCalls,
    boolean calledVerb) {}
