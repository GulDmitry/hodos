package dev.hodos.check;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

final class Mutants {

  private static final Pattern NORMATIVE = Pattern.compile("\\b(SHALL|MUST)( NOT)?\\b");
  private static final Pattern SPAN = Pattern.compile("`([^`]+)`");
  private static final Pattern NUMBER = Pattern.compile("\\b\\d+\\b");

  private static final int SWAPPED = 2;

  private Mutants() {}

  static List<String> of(String text) {
    return Stream.of(negated(text), swapped(text), changed(text))
        .flatMap(Optional::stream)
        .toList();
  }

  private static Optional<String> negated(String text) {
    Matcher matcher = NORMATIVE.matcher(text);
    if (!matcher.find()) {
      return Optional.empty();
    }
    String turned = matcher.group(2) == null ? matcher.group(1) + " NOT" : matcher.group(1);
    return Optional.of(text.substring(0, matcher.start()) + turned + text.substring(matcher.end()));
  }

  private static Optional<String> swapped(String text) {
    List<String> states = SPAN.matcher(text).results().map(MatchResult::group).distinct().toList();
    if (states.size() < SWAPPED) {
      return Optional.empty();
    }
    Map<String, String> swap = Map.of(states.get(0), states.get(1), states.get(1), states.get(0));
    return Optional.of(
        SPAN.matcher(text)
            .replaceAll(found ->
                Matcher.quoteReplacement(swap.getOrDefault(found.group(), found.group()))));
  }

  private static Optional<String> changed(String text) {
    Matcher matcher = NUMBER.matcher(text);
    if (!matcher.find()) {
      return Optional.empty();
    }
    return Optional.of(
        text.substring(0, matcher.start())
            + new BigInteger(matcher.group()).add(BigInteger.ONE)
            + text.substring(matcher.end()));
  }
}
