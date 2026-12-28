package dev.hodos.harness.session;

import dev.hodos.harness.board.ClosedTasks;
import dev.hodos.harness.board.Closure;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.process.ProcessTree;
import dev.hodos.harness.verb.Loop;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// The loop's running session as its state folder names it: the loop's pid, the session's
// transcript, the work it started, and its end.
final class LoopSession {

  private final Loop loop;

  LoopSession(Loop loop) {
    this.loop = loop;
  }

  Optional<Long> livePid() {
    return loop.context()
        .state()
        .read("pid")
        .filter(pid -> pid.matches("\\d{1,10}"))
        .map(Long::parseLong)
        .filter(pid ->
            loop.context().ports().machine().processes().stream()
                .anyMatch(row -> row.pid() == pid));
  }

  String sessionId() {
    return loop.context().state().read("session").orElse("");
  }

  Optional<Transcript> transcript() {
    String id = sessionId();
    if (id.isEmpty()) {
      return Optional.empty();
    }
    return loop.context()
        .ports()
        .agent()
        .transcript(id)
        .map(LoopSession::lines)
        .map(Transcript::of);
  }

  // A session closes only once nothing it started still runs: an agent dies with it.
  List<String> busy() {
    return Stream.concat(loop.runningWork().running().stream(), loop.agents().live().stream())
        .toList();
  }

  // The tasks the session finished are closed; one that cannot be closed refuses the verb.
  OptionalInt closeFinished(String verb) {
    Closure closure = new ClosedTasks(loop.context()).close();
    if (closure.failure().isPresent()) {
      return OptionalInt.of(refuse(verb, Refusals.doneOpen(closure), 1));
    }
    if (!closure.ids().isEmpty()) {
      tell(verb, "closed " + String.join(",", closure.ids()) + ".");
    }
    return OptionalInt.empty();
  }

  // Detached and delayed, so the tool call that ran the verb returns before its session ends.
  int end(String verb, long loopPid, String next) {
    List<Long> sessions =
        new ProcessTree(loop.context().ports().machine().processes()).sessions(loopPid);
    if (sessions.isEmpty()) {
      return refuse(verb, "no claude session under pid " + loopPid, 2);
    }
    String pids = sessions.stream().map(String::valueOf).collect(Collectors.joining(" "));
    loop.context()
        .ports()
        .programs()
        .start(
            new Program(
                List.of("sh", "-c", "sleep 3; kill -TERM " + pids),
                loop.context().repository(),
                Map.of(),
                "",
                Duration.ZERO),
            loop.context().state().file("session-end.log"));
    tell(verb, "session ends in 3 s; " + next + ".");
    return 0;
  }

  int refuse(String verb, String reason, int exit) {
    tell(verb, reason);
    return exit;
  }

  void tell(String verb, String text) {
    loop.context().terminal().err().println("hodos-loop " + verb + ": " + text);
    loop.context().terminal().err().flush();
  }

  // The time a state file records: state, never output.
  void stamp(String name) {
    loop.context().state().write(name, loop.context().ports().clock().instant() + "\n");
  }

  static List<String> lines(Path file) {
    try {
      return Files.readAllLines(file, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
