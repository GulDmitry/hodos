package dev.hodos.core.advise;

/**
 * A recommendation kind's recorded ablation: the paired change applying it made, that change's
 * standard error, and the record holding both. A change within its error is no effect.
 */
public record Measured(String kind, double change, double error, String record) {}
