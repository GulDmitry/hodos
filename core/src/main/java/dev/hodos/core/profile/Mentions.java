package dev.hodos.core.profile;

import java.util.List;

/** The mention rules of a profile: those read from pages, and those read from code. */
public record Mentions(List<MentionRule> text, List<MentionRule> code) {

  public Mentions {
    text = List.copyOf(text);
    code = List.copyOf(code);
  }
}
