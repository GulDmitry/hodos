package dev.hodos.harness.fake;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Repo;
import dev.hodos.harness.port.Worktree;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Answers each git command, its arguments joined by spaces, from the script, else exit 0; every
// call is recorded.
public final class FakeRepo implements Repo {

  private static final Outcome GREEN = new Outcome(0, "", "", false);

  private final String head;
  private final String branch;
  private final List<Worktree> worktrees;
  private final Map<String, Outcome> script;
  private final List<Call> ran = new ArrayList<>();

  public FakeRepo(
      String head, String branch, List<Worktree> worktrees, Map<String, Outcome> script) {
    this.head = head;
    this.branch = branch;
    this.worktrees = List.copyOf(worktrees);
    this.script = Map.copyOf(script);
  }

  public FakeRepo(String head, String branch, List<Worktree> worktrees) {
    this(head, branch, worktrees, Map.of());
  }

  public FakeRepo(String head, String branch) {
    this(head, branch, List.of());
  }

  public List<Call> ran() {
    return List.copyOf(ran);
  }

  @Override
  public String head() {
    return head;
  }

  @Override
  public String branch() {
    return branch;
  }

  @Override
  public List<Worktree> worktrees() {
    return worktrees;
  }

  @Override
  public Outcome git(Path folder, List<String> arguments) {
    ran.add(new Call(folder, arguments));
    return script.getOrDefault(String.join(" ", arguments), GREEN);
  }

  public record Call(Path folder, List<String> arguments) {
    public Call {
      arguments = List.copyOf(arguments);
    }
  }
}
