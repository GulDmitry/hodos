package dev.hodos.core.config;

import java.util.List;

public record Exemption(String path, List<String> gates, String reason) {

  public Exemption {
    gates = List.copyOf(gates);
  }
}
