package dev.hodos.adapter.nav;

import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Ran;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

public final class RunLog {

  private final Path file;
  private final Spending spending;

  public RunLog(Path file, Spending spending) {
    this.file = file;
    this.spending = spending;
  }

  public void clear() {
    try {
      Files.deleteIfExists(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot clear the run log " + file, e);
    }
  }

  public void append(Ran ran) {
    String cost =
        spending
            .cost(
                ran.transcript().usage().inputTokens(),
                ran.transcript().usage().outputTokens(),
                ran.transcript().usage().cacheWritten(),
                ran.transcript().usage().cacheRead())
            .stream()
            .mapToObj(each -> String.format(Locale.ROOT, "%.4f", each))
            .findFirst()
            .orElse("unknown");
    String line =
        String.join(
                "\t",
                ran.corpus(),
                ran.asked().id(),
                ran.transcript().spec().label(),
                "seed " + ran.seed(),
                ran.transcript().outcome().ending().label(),
                ran.seconds() + " s",
                ran.transcript().usage().inputTokens() + " in",
                ran.transcript().usage().outputTokens() + " out",
                cost,
                ran.transcript().usage().cacheWritten() + " cache-written",
                ran.transcript().usage().cacheRead() + " cache-read")
            + "\n";
    try {
      Files.createDirectories(file.toAbsolutePath().getParent());
      Files.writeString(file, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot append to the run log " + file, e);
    }
  }
}
