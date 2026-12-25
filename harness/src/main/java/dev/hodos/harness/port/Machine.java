package dev.hodos.harness.port;

import java.nio.file.Path;
import java.util.List;

public interface Machine {
  String power();

  String memory();

  long freeBytes(Path path);

  List<ProcessRow> processes();

  void signal(long pid, String signal);

  long keepAwake(long pid);
}
