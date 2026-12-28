package dev.hodos.harness.board;

import dev.hodos.harness.verb.Context;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// The board through the backlog CLI: its first open tasks in board order, and the In Progress
// tasks a finished loop hands back.
public final class OpenTasks {

  private static final int WIDTH = 110;

  private final Context context;

  public OpenTasks(Context context) {
    this.context = context;
  }

  public List<String> first(int count) {
    return new Commands(context)
        .run(List.of("backlog", "task", "list", "--plain", "--exclude-status", "Done"))
        .output()
        .lines()
        .filter(line -> line.strip().startsWith("["))
        .limit(count)
        .map(line -> line.length() > WIDTH ? line.substring(0, WIDTH) : line)
        .toList();
  }

  public List<String> reopenInProgress() {
    Commands commands = new Commands(context);
    Pattern id = Pattern.compile(Pattern.quote(context.config().taskPrefix()) + "-\\d+");
    List<String> ids =
        commands
            .run(List.of("backlog", "task", "list", "--plain", "-s", "In Progress"))
            .output()
            .lines()
            .map(id::matcher)
            .filter(Matcher::find)
            .map(Matcher::group)
            .distinct()
            .toList();
    for (String task : ids) {
      commands.run(List.of("backlog", "task", "edit", task, "-s", "To Do"));
    }
    return ids;
  }
}
