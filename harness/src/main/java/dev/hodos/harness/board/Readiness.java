package dev.hodos.harness.board;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

// The READY CHECK's mechanical part: every numbered plan step names a WHEN and a THEN and a
// command, and no note line says BLOCKED. Whether the scope is clear stays the session's call.
public final class Readiness {

  private static final Pattern STEP = Pattern.compile("^(\\d+)\\. .*");
  private static final Pattern COMMAND =
      Pattern.compile("(`\\./gradlew |`harness/bin/|(?i:check|done)[^:\\n]*:\\s*`)");

  public List<String> findings(List<String> plan, List<String> notes) {
    List<String> found = new ArrayList<>();
    List<String> steps = new ArrayList<>();
    String number = "";
    StringBuilder text = new StringBuilder();
    for (String line : plan) {
      var step = STEP.matcher(line);
      if (step.matches()) {
        close(number, text, steps, found);
        number = step.group(1);
        text = new StringBuilder();
      }
      text.append(line).append('\n');
    }
    close(number, text, steps, found);
    if (steps.isEmpty()) {
      found.add("plan holds no numbered step");
    }
    notes.stream()
        .filter(line -> line.contains("BLOCKED"))
        .forEach(line -> found.add("blocked: " + line.strip()));
    return found;
  }

  private static void close(
      String number, StringBuilder text, List<String> steps, List<String> found) {
    if (number.isEmpty()) {
      return;
    }
    steps.add(number);
    String body = text.toString();
    List<String> missing = new ArrayList<>();
    if (!body.contains("WHEN") || !body.contains("THEN")) {
      missing.add("no WHEN/THEN");
    }
    if (!COMMAND.matcher(body).find()) {
      missing.add("no command");
    }
    if (!missing.isEmpty()) {
      found.add("step " + number + ": " + String.join(", ", missing));
    }
  }
}
