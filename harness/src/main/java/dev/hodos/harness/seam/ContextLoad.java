package dev.hodos.harness.seam;

// The session's context growth in tokens since its first turn, and its agents still running.
public record ContextLoad(long grown, int running) {}
