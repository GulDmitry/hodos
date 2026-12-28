package dev.hodos.adapter.mcp;

import java.util.List;

public record Surface(
    String version, String instructions, List<String> nodeKinds, List<String> edgeKinds) {

  public Surface {
    nodeKinds = List.copyOf(nodeKinds);
    edgeKinds = List.copyOf(edgeKinds);
  }
}
