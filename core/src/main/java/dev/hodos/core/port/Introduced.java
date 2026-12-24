package dev.hodos.core.port;

import java.util.Optional;

/** The commit that first held a path, and its parent: empty when that commit has none. */
public record Introduced(String commit, Optional<String> parent) {}
