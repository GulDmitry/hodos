package dev.hodos.adapter.source;

import java.nio.file.Path;

public final class Source {

  private final GitSource git;

  public Source(GitSource git) {
    this.git = git;
  }

  public Path folder(String location, String ref) {
    return location.contains("://") ? git.served(location, ref) : Path.of(location);
  }
}
