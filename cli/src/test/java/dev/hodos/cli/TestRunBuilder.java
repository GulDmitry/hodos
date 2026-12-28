package dev.hodos.cli;

import java.io.PrintWriter;
import java.io.StringWriter;

final class TestRunBuilder {

  private final StringWriter out = new StringWriter();
  private final StringWriter err = new StringWriter();
  private int exit;

  TestRunBuilder run(String... args) {
    exit =
        Hodos.commandLine().setOut(new PrintWriter(out)).setErr(new PrintWriter(err)).execute(args);
    return this;
  }

  String out() {
    return out.toString();
  }

  String err() {
    return err.toString();
  }

  int exit() {
    return exit;
  }
}
