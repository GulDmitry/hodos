package dev.hodos.harness.port;

import java.time.InstantSource;

public record Ports(
    Programs programs,
    Agent agent,
    Repo repo,
    Board board,
    Usage usage,
    Machine machine,
    Pause pause,
    InstantSource clock) {}
