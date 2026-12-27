package dev.hodos.cli.compose;

import java.nio.file.Path;
import java.util.List;

public final class Hosting {

  private final List<Path> programs;
  private Progress progress;

  public Hosting(List<Path> programs, Progress progress) {
    this.programs = List.copyOf(programs);
    this.progress = progress;
  }

  public List<Path> programs() {
    return programs;
  }

  public Progress progress() {
    return progress;
  }

  public void progress(Progress shown) {
    this.progress = shown;
  }
}
