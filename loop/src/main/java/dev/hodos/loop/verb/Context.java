package dev.hodos.loop.verb;

import dev.hodos.loop.config.LoopConfig;
import dev.hodos.loop.port.Ports;
import dev.hodos.loop.state.StateDir;
import java.nio.file.Path;

public record Context(
    Path repository, Ports ports, StateDir state, LoopConfig config, Terminal terminal) {}
