package dev.hodos.core.org.render;

import java.util.List;

/** What a run produced: the pages to write, and what a person should know about the run. */
public record Generated(List<Page> pages, List<String> notices) {

  public Generated {
    pages = List.copyOf(pages);
    notices = List.copyOf(notices);
  }
}
