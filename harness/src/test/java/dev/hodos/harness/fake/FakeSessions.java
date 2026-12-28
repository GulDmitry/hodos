package dev.hodos.harness.fake;

import dev.hodos.harness.port.Agent;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

// Each session plays the next ending: it lasts its time on the clock, leaves its mark in the state
// folder, as --handoff and --done do, and exits with its code.
public final class FakeSessions implements Agent {

  private final Path state;
  private final FakeClock clock;
  private final Deque<Ending> endings;
  private final List<List<String>> flags = new ArrayList<>();

  public FakeSessions(Path state, FakeClock clock, List<Ending> endings) {
    this.state = state;
    this.clock = clock;
    this.endings = new ArrayDeque<>(endings);
  }

  public List<List<String>> flags() {
    return List.copyOf(flags);
  }

  @Override
  public int session(String sessionId, List<String> given, String prompt) {
    flags.add(List.copyOf(given));
    Ending ending = endings.removeFirst();
    clock.pause(ending.lasted());
    try {
      Files.writeString(state.resolve(ending.mark()), "");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot mark " + ending.mark(), e);
    }
    return ending.exit();
  }

  @Override
  public long headless(Path directory, List<String> given, String prompt, Path report) {
    return 0;
  }

  @Override
  public Optional<Path> transcript(String sessionId) {
    return Optional.empty();
  }

  public record Ending(String mark, Duration lasted, int exit) {}
}
