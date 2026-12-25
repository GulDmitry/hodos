package dev.hodos.core.org.draft;

import java.util.ArrayList;
import java.util.List;

/**
 * What the model is shown about one capability: its fact page, the descriptions the model of the
 * architecture gives, its copy keys, its test names and the glossary of its context. The prompt is
 * cut at the token cap, counted as four characters a token (an estimate).
 */
public record DraftRequest(
    String capability,
    String factPage,
    List<String> descriptions,
    List<String> copyKeys,
    List<String> testNames,
    List<String> glossary,
    int tokenCap) {

  static final int CHARS_PER_TOKEN = 4;
  static final String SHAPE =
      """
      Write requirements in OpenSpec's shape, nothing else:
      ### Requirement: <name>
      The system SHALL <one sentence>.
      Cites: `<fact id>` `<fact id>`

      #### Scenario: <name>
      - **WHEN** <condition>
      - **THEN** <result>

      Cite only fact ids of the fact page.
      """;

  public DraftRequest {
    descriptions = List.copyOf(descriptions);
    copyKeys = List.copyOf(copyKeys);
    testNames = List.copyOf(testNames);
    glossary = List.copyOf(glossary);
  }

  public String prompt() {
    List<String> parts = new ArrayList<>();
    parts.add("Capability: " + capability);
    parts.add("Fact page:\n" + factPage);
    section(parts, "Descriptions", descriptions);
    section(parts, "Copy keys", copyKeys);
    section(parts, "Test names", testNames);
    section(parts, "Glossary", glossary);
    String text = String.join("\n\n", parts);
    int room = Math.max(0, tokenCap * CHARS_PER_TOKEN - SHAPE.length() - 1);
    return (text.length() > room ? text.substring(0, room) : text) + "\n\n" + SHAPE;
  }

  private static void section(List<String> parts, String title, List<String> lines) {
    if (!lines.isEmpty()) {
      parts.add(title + ":\n- " + String.join("\n- ", lines));
    }
  }
}
