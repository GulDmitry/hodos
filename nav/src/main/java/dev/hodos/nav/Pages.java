package dev.hodos.nav;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

final class Pages {

  static final String GREP = "grep";
  static final String READ = "read";
  static final String LINK = "open";
  private static final ToolDefinition GREPPING =
      new ToolDefinition(
          GREP,
          "Lists every line of the tree's files holding the text: path, line, text.",
          List.of("text"));
  private static final ToolDefinition READING =
      new ToolDefinition(READ, "Prints one file of the tree as written.", List.of("path"));
  private static final ToolDefinition LINKING =
      new ToolDefinition(
          LINK, "Prints the file a link of a page you have read names.", List.of("link"));

  private final Corpus corpus;

  Pages(Corpus corpus) {
    this.corpus = corpus;
  }

  static List<ToolDefinition> rawTools() {
    return List.of(GREPPING, READING);
  }

  static List<ToolDefinition> linkTools() {
    return List.of(LINKING);
  }

  static String argument(ToolCall call, String name) {
    return call.arguments().getOrDefault(name, "");
  }

  Optional<ToolAnswer> raw(ToolCall call) {
    return switch (call.tool()) {
      case GREP -> Optional.of(grep(argument(call, "text").toLowerCase(Locale.ROOT)));
      case READ -> {
        String path = argument(call, "path");
        yield Optional.of(
            documents().contains(path)
                ? read(path)
                : ToolAnswer.refused("no file of the tree is `" + path + "`"));
      }
      default -> Optional.empty();
    };
  }

  Optional<ToolAnswer> linked(ToolCall call, Set<String> pages) {
    if (!LINK.equals(call.tool())) {
      return Optional.empty();
    }
    String link = argument(call, "link").replaceFirst("#.*$", "");
    return Optional.of(
        corpus.tree().graph().edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.LINKS && pages.contains(edge.from().value()))
            .filter(edge ->
                edge.reference().replaceFirst("#.*$", "").equals(link)
                    || edge.to().scope().equals(link))
            .map(edge -> edge.to().scope())
            .filter(documents()::contains)
            .findFirst()
            .map(this::read)
            .orElseGet(() ->
                ToolAnswer.refused(
                    "no page you have read links `" + argument(call, "link") + "`")));
  }

  String page(String path) {
    return corpus.tree().text(path).orElse("");
  }

  NavigableSet<String> documents() {
    return corpus.tree().graph().nodes().stream()
        .filter(node -> node.kind() == NodeKind.DOCUMENT)
        .map(node -> node.span().file())
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private ToolAnswer grep(String text) {
    List<String> lines = new ArrayList<>();
    documents()
        .forEach(path -> {
          List<String> read = page(path).lines().toList();
          for (int line = 0; line < read.size(); line++) {
            if (read.get(line).toLowerCase(Locale.ROOT).contains(text)) {
              lines.add(path + ":" + (line + 1) + ": " + read.get(line) + "\n");
            }
          }
        });
    return new ToolAnswer(String.join("", lines), Optional.empty(), List.of(), Optional.empty());
  }

  private ToolAnswer read(String path) {
    return new ToolAnswer(
        page(path),
        Optional.empty(),
        corpus.index().nodes().stream()
            .filter(node -> node.span().file().equals(path))
            .map(IndexNode::id)
            .toList(),
        Optional.of(path));
  }
}
