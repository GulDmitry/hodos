package dev.hodos.core.index;

import java.util.Optional;

/**
 * The store a file of an organization tree belongs to: the folder {@code <layer>/<name>/}, the
 * layer being {@code business} or {@code infrastructure}. A capability folder ends {@code
 * <layer>/<store>/<capability>}.
 */
public final class StoreFolders {

  private static final String SEPARATOR = "/";

  private StoreFolders() {}

  public static Optional<String> of(String file) {
    String[] parts = file.split(SEPARATOR, -1);
    return parts.length > 2 && isLayer(parts[0])
        ? Optional.of(parts[0] + SEPARATOR + parts[1])
        : Optional.empty();
  }

  public static Optional<String> holding(String capabilityFolder) {
    String[] parts = capabilityFolder.split(SEPARATOR, -1);
    int store = parts.length - 2;
    return store >= 1 && isLayer(parts[store - 1]) ? Optional.of(parts[store]) : Optional.empty();
  }

  private static boolean isLayer(String name) {
    return "business".equals(name) || "infrastructure".equals(name);
  }
}
