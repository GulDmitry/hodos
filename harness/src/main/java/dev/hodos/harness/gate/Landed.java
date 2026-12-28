package dev.hodos.harness.gate;

import dev.hodos.harness.port.Repo;
import dev.hodos.harness.port.Worktree;
import dev.hodos.harness.verb.Context;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

// A worktree or branch whose name starts with a prefix goes once every commit of its branch is in
// the checked-out branch by patch content; git's cherry sees a squash or a cherry-pick as landed.
// A dirty tracked file or an unlanded commit keeps it, named as a blocker; `worktree remove` forced
// twice lifts a lock.
public final class Landed {

  private final Context context;
  private final Worktrees worktrees;

  public Landed(Context context) {
    this.context = context;
    worktrees = new Worktrees(context);
  }

  public List<String> blockers(List<String> prefixes) {
    return scan(prefixes).blockers();
  }

  public List<String> sweepAll() {
    return sweep(
        List.of(context.config().taskPrefix().toLowerCase(Locale.ROOT) + "-", "worktree-agent-"));
  }

  public List<String> sweep(List<String> prefixes) {
    Scan scan = scan(prefixes);
    scan.trees().forEach(worktrees::remove);
    for (String branch : scan.branches()) {
      git(context.repository(), "branch", "-D", branch);
    }
    return scan.blockers();
  }

  private Scan scan(List<String> prefixes) {
    Repo repo = context.ports().repo();
    String current = repo.branch();
    List<Path> trees = new ArrayList<>();
    List<String> branches = new ArrayList<>();
    List<String> blockers = new ArrayList<>();
    Set<String> held = new HashSet<>();
    for (Worktree tree : repo.worktrees()) {
      if (!named(tree.branch(), prefixes)) {
        continue;
      }
      String reason = reason(tree, current);
      if (reason.isEmpty()) {
        trees.add(tree.path());
      } else {
        held.add(tree.branch());
        blockers.add(tree.path() + ": " + reason);
      }
    }
    for (String branch :
        git(context.repository(), "for-each-ref", "--format=%(refname:short)", "refs/heads/")
            .lines()
            .toList()) {
      if (!named(branch, prefixes) || held.contains(branch)) {
        continue;
      }
      if (unlanded(branch, current)) {
        blockers.add(branch + ": commits not in " + current);
      } else {
        branches.add(branch);
      }
    }
    return new Scan(trees, branches, blockers);
  }

  private String reason(Worktree tree, String current) {
    if (!git(tree.path(), "status", "--porcelain", "--untracked-files=no").isBlank()) {
      return "uncommitted tracked changes";
    }
    return unlanded(tree.branch(), current)
        ? "branch " + tree.branch() + " has commits not in " + current
        : "";
  }

  private boolean unlanded(String branch, String current) {
    return git(context.repository(), "cherry", current, branch)
        .lines()
        .anyMatch(line -> line.startsWith("+"));
  }

  private static boolean named(String branch, List<String> prefixes) {
    return prefixes.stream().anyMatch(branch::startsWith);
  }

  private String git(Path folder, String... arguments) {
    return context.ports().repo().git(folder, List.of(arguments)).output().strip();
  }

  private record Scan(List<Path> trees, List<String> branches, List<String> blockers) {}
}
