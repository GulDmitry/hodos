package dev.hodos.harness.fake;

import dev.hodos.harness.port.Board;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class FakeBoard implements Board {

  private final Map<String, String> listings;
  private final Map<String, String> taskNotes;
  private final List<String> notes = new ArrayList<>();

  public FakeBoard(Map<String, String> listings, Map<String, String> taskNotes) {
    this.listings = Map.copyOf(listings);
    this.taskNotes = Map.copyOf(taskNotes);
  }

  public FakeBoard(Map<String, String> listings) {
    this(listings, Map.of());
  }

  public List<String> notes() {
    return List.copyOf(notes);
  }

  @Override
  public String tasks(String status) {
    return listings.getOrDefault(status, "");
  }

  @Override
  public String notes(String task) {
    return taskNotes.getOrDefault(task, "");
  }

  @Override
  public void note(String task, String text) {
    notes.add(task + ": " + text);
  }
}
