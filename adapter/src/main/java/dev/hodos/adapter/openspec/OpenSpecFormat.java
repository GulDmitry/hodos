package dev.hodos.adapter.openspec;

import dev.hodos.core.port.SpecFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** OpenSpec's spec page: {@code ### Requirement:} headings with {@code #### Scenario:} blocks. */
public final class OpenSpecFormat implements SpecFormat {

  private static final String HEADING = "### Requirement:";
  private static final String SCENARIO = "#### Scenario: ";
  private static final Pattern BLOCKS = Pattern.compile("(?m)^(?=" + HEADING + ")");

  @Override
  public String requirement(String name, String statement, List<Scenario> scenarios) {
    StringBuilder text =
        new StringBuilder(heading(name)).append('\n').append(statement).append('\n');
    scenarios.forEach(scenario ->
        text.append('\n')
            .append(SCENARIO)
            .append(scenario.name())
            .append("\n- **WHEN** ")
            .append(scenario.when())
            .append("\n- **THEN** ")
            .append(scenario.then())
            .append('\n'));
    return text.toString();
  }

  @Override
  public String heading(String name) {
    return HEADING + " " + name;
  }

  @Override
  public List<Requirement> requirements(String page) {
    List<Requirement> found = new ArrayList<>();
    int line = 0;
    for (String block : BLOCKS.splitAsStream(page).toList()) {
      if (block.startsWith(HEADING)) {
        String first = block.lines().findFirst().orElse("");
        found.add(new Requirement(first.substring(HEADING.length()).strip(), line, block));
      }
      line += (int) block.lines().count();
    }
    return found;
  }

  @Override
  public String template(String citesLine) {
    return """
    Write requirements in OpenSpec's shape, nothing else:
    %s <name>
    The system SHALL <one sentence>.
    %s

    %s<name>
    - **WHEN** <condition>
    - **THEN** <result>

    Cite only fact ids of the fact page.
    """
        .formatted(HEADING, citesLine, SCENARIO);
  }

  @Override
  public String page(String title, String purpose, String requirementsNote) {
    return "# "
        + title
        + " Specification\n\n## Purpose\n\n"
        + purpose
        + "\n\n## Requirements\n\n"
        + requirementsNote
        + "\n";
  }
}
