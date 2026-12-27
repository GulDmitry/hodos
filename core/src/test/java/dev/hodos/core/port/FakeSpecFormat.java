package dev.hodos.core.port;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class FakeSpecFormat implements SpecFormat {

  private final String mark;
  private final Pattern blocks;

  public FakeSpecFormat(String mark) {
    this.mark = mark;
    this.blocks = Pattern.compile("(?m)^(?=" + Pattern.quote(mark) + ")");
  }

  @Override
  public String requirement(String name, String statement, List<Scenario> scenarios) {
    return heading(name) + "\n" + statement + "\n";
  }

  @Override
  public String heading(String name) {
    return mark + " " + name;
  }

  @Override
  public List<Requirement> requirements(String page) {
    List<Requirement> found = new ArrayList<>();
    int line = 0;
    for (String block : blocks.splitAsStream(page).toList()) {
      if (block.startsWith(mark)) {
        found.add(
            new Requirement(
                block.lines().findFirst().orElse("").substring(mark.length()).strip(),
                line,
                block));
      }
      line += (int) block.lines().count();
    }
    return found;
  }

  @Override
  public String template(String citesLine) {
    return mark + " <name>\n" + citesLine + "\n";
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
