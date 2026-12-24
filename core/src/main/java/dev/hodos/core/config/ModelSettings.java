package dev.hodos.core.config;

import java.net.URI;
import java.util.Optional;

public record ModelSettings(
    String driver, URI endpoint, String name, boolean local, Optional<String> keyVariable) {}
