package dev.hodos.harness.session;

import dev.hodos.harness.gate.Landed;
import dev.hodos.harness.port.ProcessRow;
import dev.hodos.harness.verb.Loop;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// What the loop would leave behind: task and agent worktrees and branches that are not landed,
// and the program copies of loops that no longer run. Landed ones go first.
final class Leftovers {

  private static final String COPY = "lib.";

  private final Loop loop;

  Leftovers(Loop loop) {
    this.loop = loop;
  }

  List<String> remaining() {
    List<String> items = new ArrayList<>(new Landed(loop.context()).sweepAll());
    Set<String> alive =
        loop.context().ports().machine().processes().stream()
            .map(ProcessRow::pid)
            .map(String::valueOf)
            .collect(Collectors.toSet());
    try (Stream<Path> children = Files.list(loop.context().state().folder())) {
      children
          .filter(child -> child.getFileName().toString().matches("lib\\.\\d+"))
          .filter(child -> !alive.contains(child.getFileName().toString().substring(COPY.length())))
          .forEach(child -> items.add(child + ": copy of a loop that no longer runs"));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + loop.context().state().folder(), e);
    }
    return items;
  }
}
