package dev.hodos.core.config;

import java.net.URI;
import java.nio.file.Path;
import java.util.Optional;

public record ModelSettings(
    String driver,
    Optional<URI> endpoint,
    String name,
    boolean local,
    Optional<String> keyVariable,
    Optional<String> command,
    Optional<String> keychain,
    Optional<Path> answers) {

  public ModelSettings(
      String driver,
      Optional<URI> endpoint,
      String name,
      boolean local,
      Optional<String> keyVariable,
      Optional<String> command,
      Optional<String> keychain) {
    this(driver, endpoint, name, local, keyVariable, command, keychain, Optional.empty());
  }
}
