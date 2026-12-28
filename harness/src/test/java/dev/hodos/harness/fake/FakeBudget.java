package dev.hodos.harness.fake;

import dev.hodos.harness.seam.Budget;
import dev.hodos.harness.seam.BudgetReading;

public record FakeBudget(BudgetReading read, BudgetReading battery) implements Budget {}
