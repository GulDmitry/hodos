package dev.hodos.harness.session;

import dev.hodos.harness.launch.LaunchAllowance;
import dev.hodos.harness.launch.MachineSlots;
import dev.hodos.harness.launch.Pace;
import dev.hodos.harness.launch.PaceFile;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.seam.ContextLoad;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Loop;
import java.time.Duration;
import java.util.List;
import java.util.Map;

// The session's context, the pace's hand-off growth and the launch verdict --may-launch would
// give now, on one line.
final class ContextLine {

  private final Loop loop;

  ContextLine(Loop loop) {
    this.loop = loop;
  }

  String of(Transcript transcript) {
    ContextLoad load = loop.sessionLoad().load().orElse(new ContextLoad(0, 0));
    Pace pace = new PaceFile(loop.context().state()).read();
    int spawned = loop.agents().live().size();
    int slots = new MachineSlots(loop.context()).cap();
    boolean allowed = new LaunchAllowance().refusal(load, spawned, slots, pace).isEmpty();
    HandoffVerdict verdict =
        HandoffVerdict.of(transcript.grown(), pace.handoff(), spawned + load.running(), dirty());
    return "%s running=%d launch=%s pace=%s handoff_at=%d spawned=%d slots=%d %s"
        .formatted(
            transcript.contextLine(),
            load.running(),
            allowed ? "allow" : "refuse",
            pace.word(),
            pace.handoff(),
            spawned,
            slots,
            verdict.field());
  }

  private boolean dirty() {
    Context context = loop.context();
    Outcome status =
        context
            .ports()
            .programs()
            .run(
                new Program(
                    List.of("git", "status", "--porcelain"),
                    context.repository(),
                    Map.of(),
                    "",
                    Duration.ofSeconds(30)));
    return status.output().lines().anyMatch(line -> !line.isBlank() && !committedNever(line));
  }

  // The loop never commits backlog/, so an edit there never holds a hand-off back.
  private static boolean committedNever(String line) {
    String path = line.substring(Math.min(3, line.length()));
    return path.startsWith("backlog/") || path.startsWith("\"backlog/");
  }
}
