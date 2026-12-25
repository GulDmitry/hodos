package dev.hodos.loop.port;

public record Outcome(int exit, String output, String error, boolean stopped) {}
