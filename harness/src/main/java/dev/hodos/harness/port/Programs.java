package dev.hodos.harness.port;

import java.nio.file.Path;

public interface Programs {
  Outcome run(Program program);

  int attached(Program program);

  long start(Program program, Path output);
}
