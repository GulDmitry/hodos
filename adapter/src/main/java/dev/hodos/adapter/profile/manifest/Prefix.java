package dev.hodos.adapter.profile.manifest;

import java.math.BigInteger;
import java.util.Optional;

public record Prefix(
    String namespace,
    String folder,
    String prefix,
    Optional<BigInteger> from,
    Optional<BigInteger> to,
    Optional<String> owner) {

  boolean owns(String namespace, String file, String id) {
    if (!this.namespace.equals(namespace) || !file.startsWith(folder)) {
      return false;
    }
    return number(id)
        .filter(n -> from.filter(first -> n.compareTo(first) >= 0).isPresent())
        .filter(n -> to.filter(last -> n.compareTo(last) <= 0).isPresent())
        .isPresent();
  }

  private Optional<BigInteger> number(String id) {
    String digits = id.substring(Math.min(prefix.length(), id.length()));
    return id.startsWith(prefix) && !digits.isEmpty() && digits.chars().allMatch(Character::isDigit)
        ? Optional.of(new BigInteger(digits))
        : Optional.empty();
  }
}
