package dev.hodos.harness.budget;

import dev.hodos.harness.state.StateDir;

// An until-refused budget and the mark its refusal leaves: the mark stops the budget.
public final class RefusalMark {

  private final StateDir state;

  public RefusalMark(StateDir state) {
    this.state = state;
  }

  // Unreadable budget state counts as no until-refused budget: the budget verbs report it.
  public boolean awaited() {
    try {
      return new BudgetFile(state).read().filter(OpenBudget::refused).isPresent()
          && state.read(Limits.REFUSED).isEmpty();
    } catch (Unreadable _) {
      return false;
    }
  }

  public void record(String refusal) {
    state.write(Limits.REFUSED, refusal + "\n");
  }
}
