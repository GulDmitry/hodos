package dev.hodos.adapter.profile;

import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.profile.Profile;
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
  private final InstalledHooks hooks = new InstalledHooks();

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

  public ProfileReader reader(String source, String text) {
    Profile profile = load(source, text);
    return new ProfileReader(profile, hooks.named(source, profile.hooks()));
  }

  private JsonNode read(String source, String text) {
    try {
      return yaml.read(text);
    } catch (JacksonException e) {
      throw new ProfileException(source + ": " + e.getOriginalMessage(), e);
    }
  }
}
