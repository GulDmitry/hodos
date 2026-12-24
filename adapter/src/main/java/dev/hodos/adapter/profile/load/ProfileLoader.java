package dev.hodos.adapter.profile.load;

import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.profile.ProfileDefaults;
import dev.hodos.core.profile.ProfileException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

public final class ProfileLoader {

  private final StrictYaml yaml = new StrictYaml();
  private final ProfileChecks checks = new ProfileChecks();

  public Profile load(Path file) {
    try {
      return load(file.toString(), Files.readString(file));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  public Profile load(String source, String text) {
    return checks.checked(read(source, text), source);
  }

  public ProfileDefaults defaults(String source, String text) {
    return ProfileBinding.defaults(read(source, text));
  }

  private JsonNode read(String source, String text) {
    try {
      return yaml.read(text);
    } catch (JacksonException e) {
      throw new ProfileException(source + ": " + e.getOriginalMessage(), e);
    }
  }
}
