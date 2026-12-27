package dev.hodos.harness.port;

public interface Board {
  String tasks(String status);

  String notes(String task);

  void note(String task, String text);
}
