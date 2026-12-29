package dev.hodos.harness.gate;

import dev.hodos.harness.port.Worktree;
import dev.hodos.harness.verb.Context;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// An isolated agent's `worktree-agent-*` branch outlives a merge of the branch it committed on:
// deleted when no worktree checks it out and `git cherry` shows no commit missing from HEAD.
final class AgentBranches {

  private static final String PREFIX = "worktree-agent-";

  private final Context context;

  AgentBranches(Context context) {
    this.context = context;
  }

  void settle() {
    Set<String> checkedOut =
        context.ports().repo().worktrees().stream()
            .map(Worktree::branch)
            .collect(Collectors.toSet());
    for (String branch : branches()) {
      if (checkedOut.contains(branch)) {
        continue;
      }
      if (git("cherry", "HEAD", branch).lines().anyMatch(line -> line.startsWith("+"))) {
        print("kept " + branch + ": holds a commit not on the checked-out branch");
      } else {
        git("branch", "-D", branch);
      }
    }
    new Worktrees(context).prune();
  }

  private List<String> branches() {
    return git("for-each-ref", "--format=%(refname:short)", "refs/heads/" + PREFIX + "*")
        .lines()
        .map(String::strip)
        .filter(line -> !line.isEmpty())
        .toList();
  }

  private String git(String... arguments) {
    return context.ports().repo().git(context.repository(), List.of(arguments)).output().strip();
  }

  private void print(String line) {
    context.terminal().out().println(line);
    context.terminal().out().flush();
  }
}
