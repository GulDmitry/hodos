package dev.hodos.core.profile;

import java.util.Optional;

public record Namespace(String name, String declaredIn, String reach, Optional<Source> prefixes) {}
