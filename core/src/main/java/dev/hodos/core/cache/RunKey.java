package dev.hodos.core.cache;

public record RunKey(String tool, String configuration, String meta, String earlier) {

  public static RunKey of(String tool, String configurationText, String metaHash, String earlier) {
    return new RunKey(tool, Sha256.of(configurationText), metaHash, earlier);
  }

  public String value() {
    return Sha256.of(String.join("\n", tool, configuration, meta, earlier));
  }
}
