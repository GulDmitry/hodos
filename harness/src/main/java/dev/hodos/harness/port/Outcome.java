package dev.hodos.harness.port;

public record Outcome(int exit, String output, String error, boolean stopped) {}
