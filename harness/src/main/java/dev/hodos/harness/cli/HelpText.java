package dev.hodos.harness.cli;

import dev.hodos.harness.verb.Terminal;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import picocli.CommandLine.Help.Ansi;

final class HelpText {

  private static final String RESOURCE = "help.txt";

  private static final Pattern HEADING = Pattern.compile("^(usage:|\\S[^:]*:$)(.*)$");
  private static final Pattern ROW = Pattern.compile("^  (\\S.*?)(\\s{2,}.*)?$");

  String text(Ansi ansi) {
    StringBuilder out = new StringBuilder();
    String style = "green";
    for (String line : raw().split("\n", -1)) {
      Matcher heading = HEADING.matcher(line);
      Matcher row = ROW.matcher(line);
      if (heading.matches()) {
        style = "examples:".equals(heading.group(1)) ? "cyan" : "green";
        out.append(ansi.string("@|bold,yellow " + heading.group(1) + "|@"))
            .append(heading.group(2));
      } else if (row.matches()) {
        out.append("  ")
            .append(ansi.string("@|" + style + " " + row.group(1) + "|@"))
            .append(Objects.requireNonNullElse(row.group(2), ""));
      } else {
        out.append(line);
      }
      out.append('\n');
    }
    return out.substring(0, out.length() - 1);
  }

  int usage(Terminal terminal) {
    terminal.err().print(text(terminal.ansi()));
    terminal.err().flush();
    return 2;
  }

  private static String raw() {
    try (InputStream stream =
        Objects.requireNonNull(HelpText.class.getResourceAsStream(RESOURCE), RESOURCE)) {
      return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + RESOURCE, e);
    }
  }
}
