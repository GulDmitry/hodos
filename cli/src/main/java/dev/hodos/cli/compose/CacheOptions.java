package dev.hodos.cli.compose;

import picocli.CommandLine.Option;

public final class CacheOptions {

  @Option(names = "--no-cache", description = "Reads and writes nothing under .hodos/cache/.")
  private boolean off;

  public boolean off() {
    return off;
  }
}
