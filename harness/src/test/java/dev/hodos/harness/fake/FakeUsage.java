package dev.hodos.harness.fake;

import dev.hodos.harness.port.Usage;
import java.util.Optional;

public record FakeUsage(Optional<String> report) implements Usage {}
