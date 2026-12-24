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
    @Nullable String keyVariable) {

  ModelSettings read(Path file) {
    String address = value(endpoint, "endpoint", file);
    return new ModelSettings(
        value(driver, "driver", file),
        address(address, file),
        value(name, "name", file),
        Boolean.TRUE.equals(local),
        Optional.ofNullable(keyVariable));
  }

  private static URI address(String address, Path file) {
    String refusal =
        file + ": key `model.endpoint` holds `" + address + "`, no http or https address";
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
      throw new ConfigurationException(file + ": key `model." + key + "` holds no value");
    }
    return value;
  }
}
