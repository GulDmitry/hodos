package dev.hodos.harness.fake;

// What `codexbar usage --provider claude --json` prints, with the used percentages a case sets.
public final class TestCodexbarBuilder {

  private String sessionUsed = "10";
  private String weeklyUsed = "37";
  private String weeklyReset = "2026-01-12T00:00:00Z";

  public TestCodexbarBuilder session(String used) {
    sessionUsed = used;
    return this;
  }

  public TestCodexbarBuilder weekly(String used) {
    weeklyUsed = used;
    return this;
  }

  public TestCodexbarBuilder weeklyReset(String resetsAt) {
    weeklyReset = resetsAt;
    return this;
  }

  public String build() {
    return """
    [{"provider": "claude", "usage": {
      "primary": {"usedPercent": %s, "resetsAt": "2026-01-05T10:00:00Z", "resetDescription": "in 2h"},
      "secondary": {"usedPercent": %s, "resetsAt": "%s", "resetDescription": "in 7d"},
      "updatedAt": "2026-01-05T07:55:00Z"}}]
    """
        .formatted(sessionUsed, weeklyUsed, weeklyReset);
  }
}
