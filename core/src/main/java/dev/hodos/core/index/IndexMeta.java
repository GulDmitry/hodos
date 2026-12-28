package dev.hodos.core.index;

import dev.hodos.core.digest.Sha256;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

public record IndexMeta(
    int schema,
    String tool,
    String profile,
    String profileHash,
    SortedMap<String, String> sources) {

  private static final int SCHEMA = 4;

  public IndexMeta {
    sources = Collections.unmodifiableSortedMap(new TreeMap<>(sources));
  }

  public static IndexMeta of(
      String tool, String profile, String profileText, SortedMap<String, String> texts) {
    SortedMap<String, String> hashes = new TreeMap<>();
    texts.forEach((path, text) -> hashes.put(path, Sha256.of(text)));
    return hashed(tool, profile, profileText, hashes);
  }

  public static IndexMeta hashed(
      String tool, String profile, String profileText, SortedMap<String, String> hashes) {
    return new IndexMeta(SCHEMA, tool, profile, Sha256.of(profileText), hashes);
  }

  public String hash() {
    return Sha256.of(schema + "\n" + tool + "\n" + profile + "\n" + profileHash + "\n" + sources);
  }
}
