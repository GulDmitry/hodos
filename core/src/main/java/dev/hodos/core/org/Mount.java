package dev.hodos.core.org;

import java.util.Optional;

/**
 * A code repository the organization tree reads beside its store. {@code module} names the
 * container a monorepo folder is, as {@code system/container} or the container's name alone; {@code
 * remote} is the normalised remote of the checkout, empty where none is known.
 */
public record Mount(String id, String path, Optional<String> module, Optional<String> remote) {}
