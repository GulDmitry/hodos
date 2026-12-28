package dev.hodos.adapter.sql;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class MigrationOrder implements Comparator<String> {

  private static final Pattern VERSION = Pattern.compile("^[A-Za-z]*(\\d+(?:[._]\\d+)*)");

  @Override
  public int compare(String one, String other) {
    List<BigInteger> left = version(one);
    List<BigInteger> right = version(other);
    for (int at = 0; at < Math.min(left.size(), right.size()); at++) {
      int order = left.get(at).compareTo(right.get(at));
      if (order != 0) {
        return order;
      }
    }
    int byLength = Integer.compare(left.size(), right.size());
    return byLength == 0 ? one.compareTo(other) : byLength;
  }

  private static List<BigInteger> version(String path) {
    Matcher matcher = VERSION.matcher(path.substring(path.lastIndexOf('/') + 1));
    return matcher.find()
        ? Arrays.stream(matcher.group(1).split("[._]")).map(BigInteger::new).toList()
        : List.of();
  }
}
