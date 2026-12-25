package dev.hodos.harness.run;

import dev.hodos.harness.port.Machine;
import dev.hodos.harness.verb.Loop;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;

// What runs beside the sessions and ends with the loop: caffeinate following the launcher's pid,
// its battery watch and the refusal watch.
final class Companions {

  private static final Duration POLL = Duration.ofSeconds(60);
  private static final int BATTERY_FLOOR = 4;

  private final Loop loop;
  private final Background background;
  private final RefusalWatch refusal;
  private final AtomicBoolean running = new AtomicBoolean();
  private final AtomicLong caffeinate = new AtomicLong();

  Companions(Loop loop, Background background) {
    this.loop = loop;
    this.background = background;
    this.refusal = new RefusalWatch(loop.context());
  }

  void start() {
    caffeinate.set(machine().keepAwake(LoopPid.of(loop.context().state())));
    say(
        "hodos-loop: caffeinate keeps the Mac awake; lock the screen freely (Ctrl+Cmd+Q), do not"
            + " close the lid; prefer the charger.");
    running.set(true);
    background.start(() -> watch(this::released));
    background.start(() -> watch(refusal::check));
  }

  // One look at the battery: at its floor caffeinate goes, whatever a session is doing.
  boolean released() {
    if (loop.budget().battery().exit() != BATTERY_FLOOR) {
      return false;
    }
    machine().signal(caffeinate.get(), "TERM");
    say("hodos-loop: on battery at its floor; caffeinate released.");
    return true;
  }

  void stop() {
    running.set(false);
    machine().signal(caffeinate.get(), "TERM");
  }

  private void watch(BooleanSupplier look) {
    while (running.get()) {
      loop.context().ports().pause().pause(POLL);
      if (running.get() && look.getAsBoolean()) {
        return;
      }
    }
  }

  private Machine machine() {
    return loop.context().ports().machine();
  }

  private void say(String line) {
    loop.context().terminal().err().println(line);
    loop.context().terminal().err().flush();
  }
}
