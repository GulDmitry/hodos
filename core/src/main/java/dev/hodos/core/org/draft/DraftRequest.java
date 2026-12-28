package dev.hodos.core.org.draft;

import dev.hodos.core.port.SpecFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * What the model is shown about one capability: its fact page, the descriptions the model of the
 * architecture gives, its copy keys, its test names and the glossary of its context. The prompt is
 * kept at the token cap, counted as four characters a token (an estimate): a fact page past it is
 * read in parts of whole lines, one prompt each.
 */
public record DraftRequest(
    String capability,
    String factPage,
    List<String> descriptions,
    List<String> copyKeys,
    List<String> testNames,
    List<String> glossary,
    int tokenCap,
    SpecFormat format) {

  static final int CHARS_PER_TOKEN = 4;
  static final String CITES = "Cites: `<fact id>` `<fact id>`";

  public DraftRequest {
    descriptions = List.copyOf(descriptions);
    copyKeys = List.copyOf(copyKeys);
    testNames = List.copyOf(testNames);
    glossary = List.copyOf(glossary);
  }

  public List<String> prompts() {
    String shape = format.template(CITES);
    int room = Math.max(0, tokenCap * CHARS_PER_TOKEN - shape.length() - 1);
    int fixed = text("").length();
    List<String> pages =
        text(factPage).length() <= room || fixed >= room ? List.of(factPage) : parts(room - fixed);
    return pages.stream().map(page -> cut(text(page), room) + "\n\n" + shape).toList();
  }

  private String text(String page) {
    List<String> parts = new ArrayList<>();
    parts.add("Capability: " + capability);
    parts.add("Fact page:\n" + page);
    section(parts, "Descriptions", descriptions);
    section(parts, "Copy keys", copyKeys);
    section(parts, "Test names", testNames);
    section(parts, "Glossary", glossary);
    return String.join("\n\n", parts);
  }

  private List<String> parts(int budget) {
    List<String> parts = new ArrayList<>();
    StringBuilder part = new StringBuilder();
    for (String line : factPage.lines().toList()) {
      String kept = cut(line, budget);
      if (part.length() > 0 && part.length() + 1 + kept.length() > budget) {
        parts.add(part.toString());
        part.setLength(0);
      }
      part.append(part.length() > 0 ? "\n" : "").append(kept);
    }
    parts.add(part.toString());
    return parts;
  }

  private static String cut(String text, int room) {
    return text.length() > room ? text.substring(0, room) : text;
  }

  private static void section(List<String> parts, String title, List<String> lines) {
    if (!lines.isEmpty()) {
      parts.add(title + ":\n- " + String.join("\n- ", lines));
    }
  }
}
