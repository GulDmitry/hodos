package dev.hodos.loop.verb;

import dev.hodos.loop.seam.Agents;
import dev.hodos.loop.seam.Budget;
import dev.hodos.loop.seam.EndGate;
import dev.hodos.loop.seam.Room;
import dev.hodos.loop.seam.RunningWork;
import dev.hodos.loop.seam.SessionLoad;

// What a verb is built from: the context and the seams one stream builds for another.
public record Loop(
    Context context,
    Budget budget,
    RunningWork runningWork,
    Agents agents,
    EndGate endGate,
    Room room,
    SessionLoad sessionLoad) {}
