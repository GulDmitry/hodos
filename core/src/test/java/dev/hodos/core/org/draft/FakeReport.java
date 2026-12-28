package dev.hodos.core.org.draft;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.port.DraftJudge;
import java.util.ArrayList;
import java.util.List;

final class FakeReport implements DraftJudge {

  private final String gate;
  private final String word;

  FakeReport(String gate, String word) {
    this.gate = gate;
    this.word = word;
  }

  @Override
  public List<Finding> judge(String page) {
    List<Finding> found = new ArrayList<>();
    String[] lines = page.split("\n", -1);
    for (int at = 0; at < lines.length; at++) {
      if (lines[at].contains(word)) {
        found.add(new Finding(gate, "draft.md", at + 1, "the line holds " + word));
      }
    }
    return found;
  }
}
