package dev.hodos.nav;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.IndexNode;
import java.util.Locale;

record AnswerIds(Corpus corpus) {

  String resolve(String entry) {
    if (corpus.index().nodes().stream().anyMatch(node -> node.id().equals(entry))) {
      return entry;
    }
    String wanted = titleForm(entry.replaceFirst("^\\S*#(?:\\w+:)?", ""));
    return corpus.index().nodes().stream()
        .filter(node -> node.kind() == NodeKind.REQUIREMENT)
        .filter(node -> titleForm(node.title()).equals(wanted))
        .map(IndexNode::id)
        .findFirst()
        .orElse(entry);
  }

  String shape() {
    return corpus.index().nodes().stream()
        .findFirst()
        .map(node ->
            "\nAnswer with ids, never titles. A requirement's id looks like `"
                + node.id()
                + "`, the id of the requirement titled `"
                + node.title()
                + "` of `"
                + node.span().file()
                + "`: copy that form exactly.\n")
        .orElse("");
  }

  private static String titleForm(String text) {
    return text.toLowerCase(Locale.ROOT).replaceAll("[\\s-]+", " ").strip();
  }
}
