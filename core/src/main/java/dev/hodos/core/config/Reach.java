package dev.hodos.core.config;

import java.util.List;
import java.util.Optional;

public record Reach(
    List<String> roots,
    Optional<String> siteRoot,
    List<String> siteUrls,
    List<String> index,
    Navigability navigability,
    String summaries) {

  public static final String SUMMARIES = ".hodos/summaries.json";

  public Reach {
    roots = List.copyOf(roots);
    siteUrls = List.copyOf(siteUrls);
    index = List.copyOf(index);
  }

  public Reach(
      List<String> roots,
      Optional<String> siteRoot,
      List<String> siteUrls,
      List<String> index,
      Navigability navigability) {
    this(roots, siteRoot, siteUrls, index, navigability, SUMMARIES);
  }
}
