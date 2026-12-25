package dev.hodos.loop.port;

public record ProcessRow(long pid, long parent, String command) {}
