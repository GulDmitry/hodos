package dev.hodos.harness.verb;

import dev.hodos.harness.seam.Agents;
import dev.hodos.harness.seam.Budget;
import dev.hodos.harness.seam.EndGate;
import dev.hodos.harness.seam.Room;
import dev.hodos.harness.seam.RunningWork;
import dev.hodos.harness.seam.SessionLoad;

// What a verb is built from: the context and the seams one stream builds for another.
public record Loop(
    Context context,
    Budget budget,
    RunningWork runningWork,
    Agents agents,
    EndGate endGate,
    Room room,
    SessionLoad sessionLoad) {}
