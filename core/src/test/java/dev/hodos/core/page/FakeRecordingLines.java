package dev.hodos.core.page;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class FakeRecordingLines implements Lines {

  private final List<String> lines;
  private final List<Integer> asks = new ArrayList<>();

  FakeRecordingLines(List<String> lines) {
    this.lines = List.copyOf(lines);
  }

  List<Integer> asks() {
    return List.copyOf(asks);
  }

  @Override
  public Optional<Line> after(String key) {
    int at = key.isEmpty() ? 0 : Integer.parseInt(key) + 1;
    asks.add(at);
    return at < lines.size()
        ? Optional.of(new Line(Integer.toString(at), lines.get(at), at == lines.size() - 1))
        : Optional.empty();
  }
}
