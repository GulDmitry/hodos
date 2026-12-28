package dev.hodos.proof;

import java.util.Locale;

public enum Verdict {
  PINNED("a test of the scenario fails"),
  MISLINKED("only tests of other scenarios fail"),
  UNPINNED("no test fails"),
  INCONCLUSIVE("the mutant could not be judged");

  private final String meaning;

  Verdict(String meaning) {
    this.meaning = meaning;
  }

  public String label() {
    return name().toLowerCase(Locale.ROOT);
  }

  String meaning() {
    return meaning;
  }
}
