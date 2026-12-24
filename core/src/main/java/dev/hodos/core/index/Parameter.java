package dev.hodos.core.index;

public record Parameter(
    String name, String description, boolean required, boolean many, Domain domain) {

  public enum Domain {
    TEXT,
    NODE_KIND,
    EDGE_KIND
  }

  static Parameter text(String name, String description, boolean required) {
    return new Parameter(name, description, required, false, Domain.TEXT);
  }
}
