package dev.hodos.core.profile;

import java.util.Optional;

public record FileSelector(String id, String glob, Optional<String> header) {}
