package dev.hodos.cli;

import picocli.CommandLine.Option;

final class CacheOptions {

  @Option(names = "--no-cache", description = "Reads and writes nothing under .hodos/cache/.")
  private boolean off;

  boolean off() {
    return off;
  }
}
