package dev.hodos.core.cache;

public record RunKey(String tool, String configuration, String meta) {

  public static RunKey of(String tool, String configurationText, String metaHash) {
    return new RunKey(tool, Sha256.of(configurationText), metaHash);
  }

  public String value() {
    return Sha256.of(String.join("\n", tool, configuration, meta));
  }
}
