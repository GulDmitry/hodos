package dev.hodos.harness.board;

import java.util.ArrayList;
import java.util.List;

// A task's notes hold the current state: every `Decided`, `Done`, `Measure later` and `BLOCKED`
// line stays, only the last `Next action` stays; free prose stays, for the session to judge.
public final class NotesCompaction {

  private static final String NEXT = "Next action";

  public List<String> compact(List<String> notes) {
    List<NoteBlocks.Block> blocks = NoteBlocks.of(notes);
    int last = -1;
    for (int i = 0; i < blocks.size(); i++) {
      if (NEXT.equals(blocks.get(i).keyword())) {
        last = i;
      }
    }
    List<String> kept = new ArrayList<>();
    for (int i = 0; i < blocks.size(); i++) {
      if (!NEXT.equals(blocks.get(i).keyword()) || i == last) {
        kept.addAll(blocks.get(i).lines());
      }
    }
    return kept;
  }

  public static List<String> decided(List<String> notes) {
    return NoteBlocks.of(notes).stream()
        .filter(block -> "Decided".equals(block.keyword()))
        .flatMap(block -> block.lines().stream())
        .toList();
  }
}
