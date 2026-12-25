package dev.hodos.core.org.render;

import java.util.List;

/**
 * One generated capability: a page of facts and its OpenSpec skeleton. A link names a fact homed in
 * another context, with the path of the page that holds it. A dependency is a line naming a
 * container another one depends on.
 */
public record Capability(
    String name, List<Fact> facts, List<Link> links, List<String> dependencies) {

  public Capability {
    facts = List.copyOf(facts);
    links = List.copyOf(links);
    dependencies = List.copyOf(dependencies);
  }

  public Capability(String name, List<Fact> facts, List<Link> links) {
    this(name, facts, links, List.of());
  }

  /** A fact another context names, homed where its file lives. */
  public record Link(String fact, String store, String capability) {}
}
