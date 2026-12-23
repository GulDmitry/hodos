package dev.hodos.buildtools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.LongSupplier;
import org.junit.platform.launcher.core.LauncherFactory;

public final class Reproduction {

  private final TestRun run;
  private final LongSupplier ticker;

  Reproduction(TestRun run, LongSupplier ticker) {
    this.run = run;
    this.ticker = ticker;
  }

  public static void main(String[] args) {
    String testClass = args[0];
    Report report =
        new Reproduction(new LauncherRun(LauncherFactory.create()), System::nanoTime)
            .of(testClass, Integer.parseInt(args[1]), Duration.ofSeconds(Long.parseLong(args[2])));
    String text = "%s %s".formatted(testClass, report);
    try {
      Files.writeString(Path.of(args[3]), text + "\n");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + args[3], e);
    }
    if (!report.failures().isEmpty()) {
      throw new IllegalStateException(text + ":\n  " + String.join("\n  ", report.failures()));
    }
  }

  Report of(String testClass, int runs, Duration timeout) {
    long end = ticker.getAsLong() + timeout.toNanos();
    List<String> failures = new ArrayList<>();
    int done = 0;
    while (done < runs && ticker.getAsLong() - end < 0) {
      run.once(testClass).ifPresent(failures::add);
      done++;
    }
    return new Report(runs, done, failures);
  }

  record Report(int asked, int done, List<String> failures) {

    Report {
      failures = List.copyOf(failures);
    }

    @Override
    public String toString() {
      return "ran %d of %d runs, %d failed".formatted(done, asked, failures.size());
    }
  }
}
