package dev.hodos.core.profile;

import java.util.Optional;

public record IgnoreRule(Optional<String> glob, Optional<String> block) {}
