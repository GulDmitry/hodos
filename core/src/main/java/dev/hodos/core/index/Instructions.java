package dev.hodos.core.index;

import java.util.List;

public final class Instructions {

  private static final int MOST = 2000;
  private static final int NAME = 64;
  private static final int TAIL = 80;
  private static final int BATCH = 256;

  private final String name;

  public Instructions(String name) {
    this.name = name.length() > NAME ? name.substring(0, NAME) : name;
  }

  public String entryLine() {
    return "Before changing code, read the specification `"
        + name
        + "` through its MCP tools: `route` names what a task touches, `open` reads it.\n";
  }

  public String of(IndexReads reads) {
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
    int unlisted = 0;
    String after = "";
    List<IndexNode> batch = reads.capabilities(after, BATCH);
    while (!batch.isEmpty()) {
      for (IndexNode capability : batch) {
        String line =
            "- "
                + capability.title()
                + (capability.summary().isEmpty() ? "" : ": " + capability.summary())
                + "\n";
        if (unlisted == 0 && text.length() + line.length() <= MOST - TAIL) {
          text.append(line);
        } else {
          unlisted++;
        }
      }
      after = batch.getLast().id();
      batch = reads.capabilities(after, BATCH);
    }
    if (unlisted > 0) {
      text.append("- and ")
          .append(unlisted)
          .append(" more: `route` finds the one a task touches.\n");
    }
    return text.toString();
  }
}
