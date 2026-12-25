package dev.hodos.harness.verb;

import dev.hodos.harness.config.LoopConfig;
import dev.hodos.harness.port.Ports;
import dev.hodos.harness.state.StateDir;
import java.nio.file.Path;

public record Context(
    Path repository, Ports ports, StateDir state, LoopConfig config, Terminal terminal) {}
