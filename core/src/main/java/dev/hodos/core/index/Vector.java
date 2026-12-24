package dev.hodos.core.index;

import java.util.List;

public record Vector(String hash, List<Double> values) {

  public Vector {
    values = List.copyOf(values);
  }
}
