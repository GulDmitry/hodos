package dev.hodos.harness.fake;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Repo;
import dev.hodos.harness.port.Worktree;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Answers each git command, its arguments joined by spaces, with the next outcome queued for it
// (the last one repeats), else exit 0; every command line is recorded.
public final class FakeSequencedRepo implements Repo {

  private static final Outcome GREEN = new Outcome(0, "", "", false);

  private final Map<String, Deque<Outcome>> script = new HashMap<>();
  private final List<String> ran = new ArrayList<>();

  public FakeSequencedRepo answer(String command, Outcome... outcomes) {
    script.put(command, new ArrayDeque<>(List.of(outcomes)));
    return this;
  }

  public List<String> ran() {
    return List.copyOf(ran);
  }

  @Override
  public String head() {
    return "";
  }

  @Override
  public String branch() {
    return "";
  }

  @Override
  public List<Worktree> worktrees() {
    return List.of();
  }

  @Override
  public Outcome git(Path folder, List<String> arguments) {
    String command = String.join(" ", arguments);
    ran.add(command);
    Deque<Outcome> queue = script.get(command);
    if (queue == null) {
      return GREEN;
    }
    return queue.size() > 1 ? queue.removeFirst() : queue.peekFirst();
  }
}
