package dev.hodos.adapter.profile;

import dev.hodos.adapter.markdown.MarkdownReader;
import dev.hodos.core.config.ConfigurationException;
import java.util.List;

public final class Profiles {

  private static final String OPENSPEC = "openspec";

  public String defaultName() {
    return OPENSPEC;
  }

  private List<String> names() {
    return List.of(OPENSPEC);
  }

  public MarkdownReader reader(String name) {
    if (!OPENSPEC.equals(name)) {
      throw new ConfigurationException(
          "profile `" + name + "` is not one hodos has; it has: " + String.join(", ", names()));
    }
    return new MarkdownReader();
  }
}
