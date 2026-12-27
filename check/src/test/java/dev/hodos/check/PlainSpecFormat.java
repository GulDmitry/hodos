package dev.hodos.check;

import dev.hodos.core.port.SpecFormat;
import java.util.List;

final class PlainSpecFormat implements SpecFormat {

  @Override
  public String requirement(String name, String statement, List<Scenario> scenarios) {
    return heading(name) + "\n" + statement + "\n";
  }

  @Override
  public String heading(String name) {
    return "## need " + name;
  }

  @Override
  public List<Requirement> requirements(String page) {
    return List.of();
  }

  @Override
  public String template(String citesLine) {
    return citesLine;
  }

  @Override
  public String page(String title, String purpose, String requirementsNote) {
    return title + "\n" + purpose + "\n" + requirementsNote + "\n";
  }
}
