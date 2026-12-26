package dev.hodos.harness.gate;

import dev.hodos.harness.port.Program;
import dev.hodos.harness.port.Worktree;
import dev.hodos.harness.verb.Context;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class Worktrees {

  private static final Duration LIMIT = Duration.ofSeconds(60);

  private final Context context;

  public Worktrees(Context context) {
    this.context = context;
  }

  public Path folder() {
    return context.repository().resolve(".claude").resolve("worktrees");
  }

  public void add(Path tree, String head) {
    git("worktree", "add", "-q", "--detach", tree.toString(), head);
  }

  // A red or stopped gate left its tree behind and the next `worktree add` failed.
  public void remove(Path tree) {
    git("worktree", "remove", "-f", "-f", tree.toString());
    delete(tree);
  }

  // A Gradle daemon still writing after `worktree remove` leaves a folder git no longer lists.
  public void prune() {
    git("worktree", "prune");
    Set<Path> listed =
        context.ports().repo().worktrees().stream().map(Worktree::path).collect(Collectors.toSet());
    if (!Files.isDirectory(folder())) {
      return;
    }
    Path folder = folder();
    try (Stream<Path> children = Files.list(folder)) {
      children
          .filter(Files::isDirectory)
          .filter(child -> !Files.exists(child.resolve(".git")))
          .filter(child -> !listed.contains(child) && !listed.contains(real(child)))
          .toList()
          .forEach(Worktrees::delete);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + folder, e);
    }
  }

  private String git(String... arguments) {
    List<String> command = Stream.concat(Stream.of("git"), Stream.of(arguments)).toList();
    return context
        .ports()
        .programs()
        .run(new Program(command, context.repository(), Map.of(), "", LIMIT))
        .output();
  }

  private static Path real(Path folder) {
    try {
      return folder.toRealPath();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot resolve " + folder, e);
    }
  }

  private static void delete(Path folder) {
    if (!Files.exists(folder)) {
      return;
    }
    try (Stream<Path> paths = Files.walk(folder)) {
      List<Path> all = paths.sorted(Comparator.reverseOrder()).toList();
      // A read-only folder in a build tree refuses the delete of what it holds.
      all.stream().filter(Files::isDirectory).forEach(each -> each.toFile().setWritable(true));
      for (Path path : all) {
        Files.delete(path);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot delete " + folder, e);
    }
  }
}
