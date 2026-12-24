package dev.hodos.core.advise;

public record Evidence(boolean measured, boolean harmful, String source) {

  public Evidence(boolean measured, String source) {
    this(measured, false, source);
  }
}
