package dev.hodos.loop.fake;

import dev.hodos.loop.seam.Budget;
import dev.hodos.loop.seam.BudgetReading;

public record FakeBudget(BudgetReading read, BudgetReading battery) implements Budget {}
