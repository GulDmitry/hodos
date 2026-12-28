package dev.hodos.nav;

import dev.hodos.core.index.Verb;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.ModelException;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolResult;
import dev.hodos.core.port.Turn;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class Oracle implements Model {

  private final Map<String, List<Case>> tasks;

  public Oracle(List<Case> cases) {
    tasks = cases.stream().collect(Collectors.groupingBy(Case::task));
    tasks.values().stream()
        .filter(shared -> shared.stream().map(Case::gold).distinct().count() > 1)
        .findFirst()
        .ifPresent(shared -> {
          throw new CaseException(
              "the oracle cannot tell apart the cases "
                  + shared.stream()
                      .map(each -> "`" + each.id() + "`")
                      .collect(Collectors.joining(", "))
                  + ": one task, other gold");
        });
  }

  @Override
  public Turn next(Conversation conversation, Duration within) {
    String task =
        conversation.messages().stream()
            .filter(Prompt.class::isInstance)
            .map(prompt -> ((Prompt) prompt).text())
            .findFirst()
            .orElse("");
    List<Case> asked = tasks.get(task);
    if (asked == null) {
      throw new ModelException("the oracle holds no case with the task `" + task + "`");
    }
    List<String> gold = asked.getFirst().gold();
    boolean opened = conversation.messages().stream().anyMatch(ToolResult.class::isInstance);
    List<ToolCall> calls =
        opened || gold.isEmpty()
            ? List.of(
                new ToolCall(NavRun.ANSWER, NavRun.ANSWER, Map.of("ids", String.join("\n", gold))))
            : gold.stream()
                .map(id -> new ToolCall(id, Verb.OPEN.label(), Map.of("id", id)))
                .toList();
    return new Turn("", calls, 0, 0);
  }
}
