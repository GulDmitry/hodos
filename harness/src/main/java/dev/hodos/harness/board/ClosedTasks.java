package dev.hodos.harness.board;

import dev.hodos.harness.gate.Landed;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Repo;
import dev.hodos.harness.verb.Context;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

// No session ends with a Done task on the board: its file goes in one commit with the id stub; a
// tracked file goes through git, which refuses it while it holds uncommitted edits. A task's
// worktrees and branches go with it once landed; an unlanded one refuses the close.
public final class ClosedTasks {

  private static final String TASKS = "backlog/tasks";
  private static final String STUBS = "backlog/archive/tasks";

  private final Context context;

  public ClosedTasks(Context context) {
    this.context = context;
  }

  public Closure close() {
    List<String> done = doneFiles();
    if (done.isEmpty()) {
      return new Closure(List.of(), Optional.empty());
    }
    Pattern id = Pattern.compile("(?i)" + Pattern.quote(context.config().taskPrefix()) + "-\\d+");
    final List<String> ids =
        done.stream()
            .map(id::matcher)
            .filter(Matcher::find)
            .map(found -> found.group().toUpperCase(Locale.ROOT))
            .toList();
    Landed landed = new Landed(context);
    List<String> prefixes = ids.stream().map(task -> task.toLowerCase(Locale.ROOT) + "-").toList();
    List<String> blockers = landed.blockers(prefixes);
    if (!blockers.isEmpty()) {
      return new Closure(ids, Optional.of(String.join("\n", blockers)));
    }
    new IdFloor(context).stub(done);
    Repo repo = context.ports().repo();
    Path root = context.repository();
    List<String> tracked = new ArrayList<>();
    for (String file : done) {
      if (repo.git(root, List.of("ls-files", "--error-unmatch", "--", file)).exit() == 0) {
        tracked.add(file);
      } else {
        delete(file);
      }
    }
    List<String> paths = Stream.concat(tracked.stream(), Stream.of(STUBS)).toList();
    Optional<String> failure =
        tracked.isEmpty()
            ? Optional.empty()
            : failure(repo.git(root, withPaths(List.of("rm", "-q", "--"), tracked)));
    failure = failure.or(() -> failure(repo.git(root, List.of("add", "--all", "--", STUBS))));
    if (failure.isEmpty()
        && repo.git(root, withPaths(List.of("diff", "--cached", "--quiet", "--"), paths)).exit()
            != 0) {
      failure =
          failure(
              repo.git(
                  root,
                  withPaths(
                      List.of(
                          "commit",
                          "-q",
                          "-m",
                          String.join(",", ids)
                              + " closed: the task file goes, its facts live in their homes",
                          "--"),
                      paths)));
    }
    if (failure.isEmpty()) {
      landed.sweep(prefixes);
    }
    return new Closure(ids, failure);
  }

  private List<String> doneFiles() {
    Path folder = context.repository().resolve(TASKS);
    if (!Files.isDirectory(folder)) {
      return List.of();
    }
    try (Stream<Path> files = Files.list(folder)) {
      return files
          .filter(file -> file.getFileName().toString().endsWith(".md"))
          .filter(ClosedTasks::done)
          .map(file -> TASKS + "/" + file.getFileName())
          .sorted()
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + folder, e);
    }
  }

  private static boolean done(Path file) {
    try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
      return lines.anyMatch("status: Done"::equals);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private void delete(String file) {
    try {
      Files.deleteIfExists(context.repository().resolve(file));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot remove " + file, e);
    }
  }

  private static List<String> withPaths(List<String> verb, List<String> paths) {
    return Stream.concat(verb.stream(), paths.stream()).toList();
  }

  private static Optional<String> failure(Outcome outcome) {
    return outcome.exit() == 0
        ? Optional.empty()
        : Optional.of((outcome.output() + outcome.error()).strip());
  }
}
