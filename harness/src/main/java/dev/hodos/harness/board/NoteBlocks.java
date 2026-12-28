package dev.hodos.harness.board;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Notes split into the blocks a keyword opens: `Decided` keeps its bullets and wrapped lines up to
// an unindented label line, `Next action` its indented lines, any other keyword ends at a blank
// line, a bullet, a label line or the next keyword.
final class NoteBlocks {

  private static final String NEXT_ACTION = "Next action";
  private static final String DECIDED = "Decided";
  private static final Pattern KEYWORD =
      Pattern.compile("^(?:- )?(Decided|Next action|Measure later|Done|BLOCKED)\\b.*");
  private static final Pattern LABEL = Pattern.compile("^[A-Z][A-Za-z ]*:( .*)?$");

  private static final Pattern DECIDED_END = Pattern.compile("^[A-Z][^:]*:.*");

  private NoteBlocks() {}

  static List<Block> of(List<String> notes) {
    List<Block> blocks = new ArrayList<>();
    List<String> current = null;
    String keyword = "";
    for (String line : notes) {
      Matcher found = KEYWORD.matcher(line);
      if (found.matches()) {
        blocks.add(new Block(keyword, current == null ? List.of() : current));
        keyword = found.group(1);
        current = new ArrayList<>(List.of(line));
      } else if (current != null && continues(keyword, current.get(0), line)) {
        current.add(line);
      } else {
        blocks.add(new Block(keyword, current == null ? List.of() : current));
        keyword = "";
        current = new ArrayList<>(List.of(line));
      }
    }
    blocks.add(new Block(keyword, current == null ? List.of() : current));
    return blocks.stream().filter(block -> !block.lines().isEmpty()).toList();
  }

  private static boolean continues(String keyword, String first, String line) {
    if (keyword.isEmpty() || line.isBlank()) {
      return false;
    }
    boolean indented = line.startsWith(" ");
    if (NEXT_ACTION.equals(keyword)) {
      return indented || (first.startsWith("- ") && line.startsWith("- "));
    }
    if (DECIDED.equals(keyword)) {
      return indented || line.startsWith("- ") || !DECIDED_END.matcher(line).matches();
    }
    return !line.startsWith("- ") && !LABEL.matcher(line).matches();
  }

  record Block(String keyword, List<String> lines) {}
}
