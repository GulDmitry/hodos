package dev.hodos.adapter.config;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.ModelSettings;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

record ModelKey(
    @Nullable String driver,
    @Nullable String endpoint,
    @Nullable String name,
    @Nullable Boolean local,
    @Nullable String keyVariable,
    @Nullable String command,
    @Nullable String keychain,
    @Nullable String answers) {

  ModelSettings read(Path file, String under) {
    return new ModelSettings(
        value(driver, under + ".driver", file),
        Optional.ofNullable(endpoint).map(address -> address(address, under, file)),
        value(name, under + ".name", file),
        Boolean.TRUE.equals(local),
        Optional.ofNullable(keyVariable),
        Optional.ofNullable(command),
        Optional.ofNullable(keychain),
        Optional.ofNullable(answers).map(folder -> folder(folder, under, file)));
  }

  private static Path folder(String folder, String under, Path file) {
    if (folder.isBlank()) {
      throw new ConfigurationException(file + ": key `" + under + ".answers` holds no value");
    }
    return file.toAbsolutePath().resolveSibling(folder).normalize();
  }

  private static URI address(String address, String under, Path file) {
    String refusal =
        file + ": key `" + under + ".endpoint` holds `" + address + "`, no http or https address";
    URI uri;
    try {
      uri = new URI(address);
    } catch (URISyntaxException e) {
      throw new ConfigurationException(refusal, e);
    }
    String scheme = Objects.requireNonNullElse(uri.getScheme(), "");
    if ((!"http".equals(scheme) && !"https".equals(scheme)) || uri.getHost() == null) {
      throw new ConfigurationException(refusal);
    }
    return uri;
  }

  private static String value(@Nullable String value, String key, Path file) {
    if (value == null || value.isBlank()) {
      throw new ConfigurationException(file + ": key `" + key + "` holds no value");
    }
    return value;
  }
}
