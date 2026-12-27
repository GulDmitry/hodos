package dev.hodos.core.org.render;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.stream.Stream;

final class Fingerprint {

  private static final int LENGTH = 16;

  private Fingerprint() {}

  static String of(Stream<String> sources) {
    String algorithm = "SHA-256";
    try {
      MessageDigest digest = MessageDigest.getInstance(algorithm);
      sources
          .sorted()
          .forEach(source -> {
            digest.update(source.getBytes(StandardCharsets.UTF_8));
            digest.update((byte) '\n');
          });
      return HexFormat.of().formatHex(digest.digest()).substring(0, LENGTH);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(algorithm + " is part of every JDK", e);
    }
  }

  static String of(Capability capability) {
    return of(
        Stream.of(
                capability.facts().stream().map(fact -> fact.id() + "@" + fact.path()),
                capability.links().stream()
                    .map(link -> link.fact() + ">" + link.store() + "/" + link.capability()),
                capability.dependencies().stream())
            .flatMap(each -> each));
  }
}
