package dev.hodos.harness.seam;

// The budget line as --limits prints it, and its exit: 0 go on, 3 wait for the reset, 4 stop, 2
// unknown.
public record BudgetReading(String line, int exit) {}
