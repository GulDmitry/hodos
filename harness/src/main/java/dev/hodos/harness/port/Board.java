package dev.hodos.harness.port;

public interface Board {
  String tasks(String status);

  void note(String task, String text);
}
