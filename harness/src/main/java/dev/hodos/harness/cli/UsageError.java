package dev.hodos.harness.cli;

import dev.hodos.harness.verb.Terminal;
import picocli.CommandLine.IParameterExceptionHandler;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.UnmatchedArgumentException;

final class UsageError implements IParameterExceptionHandler {

  private final Terminal terminal;

  UsageError(Terminal terminal) {
    this.terminal = terminal;
  }

  @Override
  public int handleParseException(ParameterException exception, String[] arguments) {
    terminal.err().println(first(exception));
    terminal.err().println("Try `hodos-loop --help`.");
    terminal.err().flush();
    return 2;
  }

  private static String first(ParameterException exception) {
    if (exception instanceof UnmatchedArgumentException unmatched
        && !unmatched.getUnmatched().isEmpty()) {
      String line =
          "hodos-loop: unknown mode or option `" + unmatched.getUnmatched().getFirst() + "`.";
      return unmatched.getSuggestions().isEmpty()
          ? line
          : line + " Did you mean `" + unmatched.getSuggestions().getFirst() + "`?";
    }
    return "hodos-loop: " + exception.getMessage();
  }
}
