package dev.hodos.harness.session;

import dev.hodos.harness.launch.LaunchAllowance;
import dev.hodos.harness.launch.MachineSlots;
import dev.hodos.harness.launch.Pace;
import dev.hodos.harness.launch.PaceFile;
import dev.hodos.harness.seam.ContextLoad;
import dev.hodos.harness.verb.Loop;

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
    return "%s running=%d launch=%s pace=%s handoff=%d spawned=%d slots=%d"
        .formatted(
            transcript.contextLine(),
            load.running(),
            allowed ? "allow" : "refuse",
            pace.word(),
            pace.handoff(),
            spawned,
            slots);
  }
}
