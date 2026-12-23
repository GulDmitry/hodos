package dev.hodos.core.index;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.HexFormat;
import java.util.SortedMap;
import java.util.TreeMap;

public record IndexMeta(
    int schema, String profile, String profileHash, SortedMap<String, String> sources) {

  private static final int SCHEMA = 2;
  private static final String DIGEST = "SHA-256";

  public IndexMeta {
    sources = Collections.unmodifiableSortedMap(new TreeMap<>(sources));
  }

  public static IndexMeta of(String profile, String profileText, SortedMap<String, String> texts) {
    SortedMap<String, String> hashes = new TreeMap<>();
    texts.forEach((path, text) -> hashes.put(path, sha256(text)));
    return new IndexMeta(SCHEMA, profile, sha256(profileText), hashes);
  }

  public String hash() {
    return sha256(schema + "\n" + profile + "\n" + profileHash + "\n" + sources);
  }

  private static String sha256(String text) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance(DIGEST).digest(text.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("No " + DIGEST + " on this Java platform", e);
    }
  }
}
