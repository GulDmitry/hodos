package dev.hodos.harness.verb;

import java.io.PrintWriter;
import picocli.CommandLine.Help.Ansi;

public record Terminal(PrintWriter out, PrintWriter err, Ansi ansi) {

  public int notBuilt(String verb) {
    err.println("hodos-loop " + verb + ": not built");
    err.flush();
    return 2;
  }
}
