package dev.hodos.cli;

import picocli.CommandLine;

public final class Hodos {

  private Hodos() {}

  public static void main(String[] args) {
    System.exit(commandLine().execute(args));
  }

  static CommandLine commandLine() {
    return new CommandLine(new HodosCommand());
  }
}
