package dev.hodos.adapter.profile.mention;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

final class Ranges {

  private static final BigInteger WIDEST = BigInteger.valueOf(1000);

  private Ranges() {}

  static List<String> expand(String first, Optional<String> last) {
    int start = digitsFrom(first);
    if (last.isEmpty()
        || start == first.length()
        || digitsFrom(last.get()) == last.get().length()) {
      return List.of(first);
    }
    String prefix = first.substring(0, start);
    String digits = first.substring(start);
    BigInteger from = new BigInteger(digits);
    BigInteger to = new BigInteger(last.get().substring(digitsFrom(last.get())));
    int width = digits.startsWith("0") ? digits.length() : 0;
    BigInteger span = to.subtract(from);
    if (span.signum() < 0 || span.compareTo(WIDEST) >= 0) {
      return List.of(first, prefix + padded(to, width));
    }
    return IntStream.rangeClosed(0, span.intValueExact())
        .mapToObj(step -> prefix + padded(from.add(BigInteger.valueOf(step)), width))
        .toList();
  }

  private static int digitsFrom(String id) {
    int start = id.length();
    while (start > 0 && Character.isDigit(id.charAt(start - 1))) {
      start--;
    }
    return start;
  }

  private static String padded(BigInteger n, int width) {
    String digits = n.toString();
    return "0".repeat(Math.max(0, width - digits.length())) + digits;
  }
}
