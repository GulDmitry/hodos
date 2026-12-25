package dev.hodos.core.nav;

public record TaskRun(String task, String arm, int seed, boolean passed, int tokens, int steps) {}
