package dev.hodos.harness.budget;

import java.io.PrintWriter;
import java.util.List;

// What a --limits mode prints and its exit: 0 go on, 3 wait for the session reset, 4 stop, 2
// unknown.
public record Verdict(List<String> lines, int exit) {

  public Verdict {
    lines = List.copyOf(lines);
  }

  int printTo(PrintWriter out) {
    lines.forEach(out::println);
    out.flush();
    return exit;
  }
}
