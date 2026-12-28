package dev.hodos.harness.seam;

public interface Budget {
  BudgetReading read();

  // The battery floor alone, read without the usage: exit 4 on battery at or under it.
  BudgetReading battery();
}
