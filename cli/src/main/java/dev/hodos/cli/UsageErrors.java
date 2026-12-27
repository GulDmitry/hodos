package dev.hodos.cli;

import java.io.PrintWriter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import picocli.CommandLine;
import picocli.CommandLine.IParameterExceptionHandler;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.UnmatchedArgumentException;

final class UsageErrors implements IParameterExceptionHandler {

  private static final int NEAR = 2;
  private static final Pattern CANDIDATES = Pattern.compile("(expected one of \\[)([^\\]]*)(\\])");

  @Override
  public int handleParseException(ParameterException error, String[] args) {
    CommandLine line = error.getCommandLine();
    report(line.getErr(), error, line);
    return line.getCommandSpec().exitCodeOnInvalidInput();
  }

  private static void report(PrintWriter err, ParameterException error, CommandLine line) {
    err.println(lowerCandidates(String.valueOf(error.getMessage())));
    suggestion(error).ifPresent(err::println);
    err.println("Try `" + line.getCommandSpec().qualifiedName(" ") + " --help`.");
    err.flush();
  }

  private static String lowerCandidates(String message) {
    Matcher found = CANDIDATES.matcher(message);
    return found.replaceAll(match ->
        Matcher.quoteReplacement(
            match.group(1) + match.group(2).toLowerCase(java.util.Locale.ROOT) + match.group(3)));
  }

  private static Optional<String> suggestion(ParameterException error) {
    if (!(error instanceof UnmatchedArgumentException unmatched)
        || unmatched.getUnmatched().isEmpty()) {
      return Optional.empty();
    }
    String typed = unmatched.getUnmatched().get(0);
    List<String> known =
        typed.startsWith("-")
            ? unmatched.getCommandLine().getCommandSpec().optionsMap().keySet().stream().toList()
            : unmatched.getCommandLine().getSubcommands().keySet().stream().toList();
    return known.stream()
        .filter(name -> distance(typed, name) <= NEAR)
        .min(Comparator.comparingInt(name -> distance(typed, name)))
        .map(name -> "Did you mean " + name + "?");
  }

  static int distance(String left, String right) {
    int[] previous =
        Stream.iterate(0, i -> i + 1).limit(right.length() + 1L).mapToInt(i -> i).toArray();
    for (int i = 1; i <= left.length(); i++) {
      int[] current = new int[right.length() + 1];
      current[0] = i;
      for (int j = 1; j <= right.length(); j++) {
        int substitution = previous[j - 1] + (left.charAt(i - 1) == right.charAt(j - 1) ? 0 : 1);
        current[j] = Math.min(substitution, Math.min(previous[j], current[j - 1]) + 1);
      }
      previous = current;
    }
    return previous[right.length()];
  }
}
