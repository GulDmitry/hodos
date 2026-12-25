package dev.hodos.harness.port;

import java.nio.file.Path;
import java.util.List;

public interface Machine {
  String power();

  String memory();

  long freeBytes(Path path);

  List<ProcessRow> processes();

  // The process asking: a verb's own JVM.
  default long self() {
    return ProcessHandle.current().pid();
  }

  void signal(long pid, String signal);

  long keepAwake(long pid);
}
