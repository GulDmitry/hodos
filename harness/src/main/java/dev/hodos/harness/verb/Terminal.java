package dev.hodos.harness.verb;

import java.io.PrintWriter;

public record Terminal(PrintWriter out, PrintWriter err) {

  public int notBuilt(String verb) {
    err.println("hodos-loop " + verb + ": not built");
    err.flush();
    return 2;
  }
}
