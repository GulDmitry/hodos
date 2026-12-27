package dev.hodos.harness.gate;

import dev.hodos.harness.verb.Context;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

// The task a red result belongs to, in order: the task of the last merged branch named
// `<prefix>-<n>-<slug>` while it is open; the In Progress task whose notes name the head's fixup
// target (its subject) or the short hash of a commit past the upstream sharing that target; the
// newest In Progress task, else the first open one.
final class RedTask {

  private static final String FIXUP = "fixup! ";

  private final Context context;
  private final Pattern id;

  RedTask(Context context) {
    this.context = context;
    this.id = Pattern.compile("\\b" + Pattern.quote(context.config().taskPrefix()) + "-\\d+");
  }

  Optional<String> of(List<String> branches) {
    List<String> inProgress = open("In Progress");
    List<String> open = new ArrayList<>(inProgress);
    open.addAll(open("To Do"));
    Optional<String> named = named(branches).filter(open::contains);
    if (named.isPresent()) {
      return named;
    }
    List<String> terms = inProgress.isEmpty() ? List.of() : terms();
    for (String task : inProgress) {
      String notes = context.ports().board().notes(task);
      if (terms.stream().anyMatch(notes::contains)) {
        return Optional.of(task);
      }
    }
    return open.stream().findFirst();
  }

  private Optional<String> named(List<String> branches) {
    String prefix = context.config().taskPrefix();
    Pattern branch = Pattern.compile("(?i)" + Pattern.quote(prefix) + "-(\\d+)-.+", Pattern.DOTALL);
    return branches.stream()
        .flatMap(name -> {
          Matcher matcher = branch.matcher(name);
          return matcher.matches()
              ? Stream.of(prefix.toUpperCase(Locale.ROOT) + "-" + matcher.group(1))
              : Stream.<String>empty();
        })
        .reduce((first, last) -> last);
  }

  private List<String> open(String status) {
    Matcher matcher = id.matcher(context.ports().board().tasks(status));
    List<String> tasks = new ArrayList<>();
    while (matcher.find()) {
      tasks.add(matcher.group());
    }
    return tasks;
  }

  // The head's subject and short hash, and, for a fixup, the target's subject and every commit
  // past the upstream that is the target or one of its fixups.
  private List<String> terms() {
    List<String[]> commits = log("@{upstream}..HEAD");
    if (commits.isEmpty()) {
      commits = log("-1");
    }
    if (commits.isEmpty()) {
      return List.of();
    }
    String target = target(commits.get(0)[1]);
    List<String> terms = new ArrayList<>(List.of(target));
    for (String[] commit : commits) {
      if (commit[1].equals(target)
          || (commit[1].startsWith(FIXUP) && target(commit[1]).equals(target))) {
        terms.add(commit[0]);
      }
    }
    terms.removeIf(String::isBlank);
    return terms;
  }

  private List<String[]> log(String range) {
    var outcome =
        context
            .ports()
            .repo()
            .git(context.repository(), List.of("log", "--format=%h%x09%s", range));
    if (outcome.exit() != 0) {
      return List.of();
    }
    return outcome
        .output()
        .lines()
        .filter(line -> line.contains("\t"))
        .map(line -> line.split("\t", 2))
        .toList();
  }

  private static String target(String subject) {
    String text = subject;
    while (text.startsWith(FIXUP)) {
      text = text.substring(FIXUP.length());
    }
    return text;
  }
}
