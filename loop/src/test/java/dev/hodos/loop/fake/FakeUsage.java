package dev.hodos.loop.fake;

import dev.hodos.loop.port.Usage;
import java.util.Optional;

public record FakeUsage(Optional<String> report) implements Usage {}
