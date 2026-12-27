package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.ModelException;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.SpecTree;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class SummaryWriter {

  private static final int QUERIES = 6;
  private static final Pattern PREFIX = Pattern.compile("^(\\S+: )");
  private static final Pattern LIST_MARK = Pattern.compile("^(?:[-*]|\\d+[.)])\\s+");
  private static final String SYSTEM =
      "You write search text for one requirement of a specification. Answer in plain text, no"
          + " markdown. Line 1: one sentence that says what the requirement demands. Lines 2 to "
          + (QUERIES + 1)
          + ": one query a person would type to find this requirement, each on its own line,"
          + " using words the requirement text does not hold. Nothing else.";

  private final Model model;
  private final Summary summary;
  private final Asking asking;

  public SummaryWriter(Model model, Summary summary, Asking asking) {
    this.model = model;
    this.summary = summary;
    this.asking = asking;
  }

  public Written write(Index index, SpecTree tree, List<GeneratedSummary> kept) {
    Open open = new Open(tree);
    Map<String, GeneratedSummary> byId =
        kept.stream().collect(Collectors.toMap(GeneratedSummary::id, each -> each));
    List<GeneratedSummary> entries = new ArrayList<>();
    int calls = 0;
    Optional<String> failure = Optional.empty();
    for (IndexNode node : index.nodes().stream().filter(SummaryWriter::requirement).toList()) {
      String source = open.answer(node);
      GeneratedSummary held = byId.get(node.id());
      if (held != null && held.freshFor(source)) {
        entries.add(held);
      } else if (failure.isEmpty()) {
        calls++;
        try {
          entries.add(asked(node, source));
        } catch (ModelException e) {
          failure = Optional.of(node.id() + ": " + e.getMessage());
        }
      }
    }
    entries.sort(Comparator.comparing(GeneratedSummary::id));
    return new Written(entries, calls, failure);
  }

  private GeneratedSummary asked(IndexNode node, String source) {
    String answer =
        model
            .next(
                new Conversation(
                    SYSTEM, List.of(new Prompt(node.title() + "\n\n" + source)), List.of()),
                asking.within())
            .text();
    List<String> lines = answer.lines().map(String::strip).filter(line -> !line.isEmpty()).toList();
    Matcher prefix = PREFIX.matcher(node.summary());
    String head = lines.isEmpty() ? "" : lines.getFirst();
    String text =
        (prefix.find() ? prefix.group(1) : "") + summary.cut(Prose.of(head)).orElse(node.title());
    List<String> queries =
        lines.stream()
            .skip(1)
            .map(line -> LIST_MARK.matcher(line).replaceFirst(""))
            .limit(QUERIES)
            .toList();
    return GeneratedSummary.of(node.id(), source, text, queries, asking.name());
  }

  private static boolean requirement(IndexNode node) {
    return node.kind() == NodeKind.REQUIREMENT;
  }

  public record Asking(String name, Duration within) {}

  public record Written(List<GeneratedSummary> entries, int calls, Optional<String> failure) {

    public Written {
      entries = List.copyOf(entries);
    }
  }
}
