package dev.hodos.harness.cli;

import dev.hodos.harness.verb.Terminal;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

final class HelpText {

  String text() {
    try (InputStream stream =
        Objects.requireNonNull(HelpText.class.getResourceAsStream("help.txt"), "help.txt")) {
      return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the help text", e);
    }
  }

  int usage(Terminal terminal) {
    terminal.err().print(text());
    terminal.err().flush();
    return 2;
  }
}
