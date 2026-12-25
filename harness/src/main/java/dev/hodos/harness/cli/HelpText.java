package dev.hodos.harness.cli;

import dev.hodos.harness.verb.Terminal;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import picocli.CommandLine.Help.Ansi;

final class HelpText {

  private static final String RESOURCE = "help.txt";

  private static final Pattern HEADING = Pattern.compile("^(usage:|\\S[^:]*:$)(.*)$");
  private static final Pattern ROW = Pattern.compile("^  (\\S.*?)(\\s{2,}.*)?$");

  private static final int DEFAULT_WIDTH = 120;
  private static final int NARROWEST = 40;

  private final int width;

  HelpText(Map<String, String> environment) {
    this.width = width(environment.getOrDefault("COLUMNS", ""));
  }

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
        String gap = Objects.requireNonNullElse(row.group(2), "");
        String name = row.group(1);
        String description = gap.strip();
        int indent = 2 + name.length() + gap.length() - description.length();
        out.append("  ")
            .append(ansi.string("@|" + style + " " + name + "|@"))
            .append(gap, 0, gap.length() - description.length())
            .append(folded(description, indent));
      } else {
        int indent = line.length() - line.stripLeading().length();
        out.append(line, 0, indent).append(folded(line.strip(), indent));
      }
      out.append('\n');
    }
    return out.substring(0, out.length() - 1);
  }

  // The first line starts after its head, so it has width - indent columns like every other.
  private String folded(String text, int indent) {
    int room = Math.max(width - indent, NARROWEST);
    StringBuilder out = new StringBuilder();
    int used = 0;
    for (String word : text.split(" ", -1)) {
      if (used > 0 && used + 1 + word.length() > room) {
        out.append('\n').append(" ".repeat(indent));
        used = 0;
      } else if (used > 0) {
        out.append(' ');
        used++;
      }
      out.append(word);
      used += word.length();
    }
    return out.toString();
  }

  private static int width(String columns) {
    try {
      return columns == null
          ? DEFAULT_WIDTH
          : Math.max(Integer.parseInt(columns.strip()), NARROWEST);
    } catch (NumberFormatException e) {
      return DEFAULT_WIDTH;
    }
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
