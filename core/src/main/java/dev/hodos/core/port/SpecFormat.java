package dev.hodos.core.port;

import java.util.List;

/**
 * How a format writes and reads the requirements of a spec page: the heading text, the scenario
 * clauses and the page skeleton belong to the format, never to the caller. A requirement a format
 * writes is read back by the same format.
 */
public interface SpecFormat {

  /** A requirement found on a page: its name, its heading line (from 0) and its whole text. */
  record Requirement(String name, int line, String text) {

    public String body() {
      return String.join("\n", text.lines().skip(1).toList());
    }
  }

  record Scenario(String name, String when, String then) {}

  String requirement(String name, String statement, List<Scenario> scenarios);

  String heading(String name);

  List<Requirement> requirements(String page);

  String template(String citesLine);

  String page(String title, String purpose, String requirementsNote);
}
