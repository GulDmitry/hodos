package dev.hodos.core.config;

import java.net.URI;
import java.util.Optional;

public record ModelSettings(
    String driver,
    Optional<URI> endpoint,
    String name,
    boolean local,
    Optional<String> keyVariable,
    Optional<String> command,
    Optional<String> keychain) {}
