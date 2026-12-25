package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import java.util.List;

public final class Instructions {

  private static final int MOST = 2000;
  private static final int NAME = 64;
  private static final int TAIL = 80;

  private final String name;

  public Instructions(String name) {
    this.name = name.length() > NAME ? name.substring(0, NAME) : name;
  }

  public String entryLine() {
    return "Before changing code, read the specification `"
        + name
        + "` through its MCP tools: `route` names what a task touches, `open` reads it.\n";
  }

  public String of(Index index) {
    String preamble =
        "`"
            + name
            + "` is a specification served read-only. Find what a task needs before reading"
            + " code: `route` ranks the capabilities and requirement ids a task or a path"
            + " touches, `search` ranks nodes by words, `index` lists every requirement,"
            + " `open` reads one to five ids verbatim, `neighbours` follows an id's edges. A"
            + " cut answer ends with a continuation id to pass as `continue`.\n\n"
            + "Capabilities:\n";
    StringBuilder text = new StringBuilder(preamble);
    List<IndexNode> capabilities =
        index.nodes().stream().filter(node -> node.kind() == NodeKind.CAPABILITY).toList();
    int listed = 0;
    for (IndexNode capability : capabilities) {
      String line =
          "- "
              + capability.title()
              + (capability.summary().isEmpty() ? "" : ": " + capability.summary())
              + "\n";
      if (text.length() + line.length() > MOST - TAIL) {
        break;
      }
      text.append(line);
      listed++;
    }
    if (listed < capabilities.size()) {
      text.append("- and ")
          .append(capabilities.size() - listed)
          .append(" more: `route` finds the one a task touches.\n");
    }
    return text.toString();
  }
}
