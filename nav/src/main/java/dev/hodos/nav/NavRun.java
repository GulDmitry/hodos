package dev.hodos.nav;

import dev.hodos.core.config.NavLimits;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Outcome;
import dev.hodos.core.nav.Step;
import dev.hodos.core.nav.Transcript;
import dev.hodos.core.page.Tokens;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Message;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.ModelException;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import dev.hodos.core.port.ToolResult;
import dev.hodos.core.port.Turn;
import dev.hodos.core.port.Usage;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class NavRun {

  public static final String ANSWER = "answer";

  private static final String SYSTEM =
      "You find the requirements of a specification that a task needs. Read it with the tools you"
          + " are given; every call counts. End by calling `answer` with the ids of those"
          + " requirements, one per entry of its list, or with none when the specification holds"
          + " none.";
  private static final ToolDefinition ANSWERING =
      new ToolDefinition(
          ANSWER,
          "Ends the run naming the ids of the requirements the task needs: a list, one id per"
              + " entry, for example `check#requirement:links-resolve`.",
          List.of("ids"),
          List.of("ids"));
  private static final String NO_CALL = "call a tool, or end the run with `answer`";

  private final Model model;
  private final NavLimits limits;
  private final InstantSource clock;

  public NavRun(Model model, NavLimits limits, InstantSource clock) {
    this.model = model;
    this.limits = limits;
    this.clock = clock;
  }

  public List<Transcript> run(ArmTools tools, List<Case> cases) {
    verify(tools, cases);
    return cases.stream().map(asked -> new Walk(tools, asked).run()).toList();
  }

  public void verify(ArmTools tools, List<Case> cases) {
    Set<String> ids = tools.ids();
    String stale =
        cases.stream()
            .flatMap(asked ->
                asked.gold().stream()
                    .filter(gold -> !ids.contains(gold))
                    .map(gold ->
                        "case `"
                            + asked.id()
                            + "` names the requirement `"
                            + gold
                            + "`, which the tree does not hold"))
            .collect(Collectors.joining("; "));
    if (!stale.isEmpty()) {
      throw new CaseException(stale);
    }
  }

  private final class Walk {

    private final ArmTools tools;
    private final String caseId;
    private final List<ToolDefinition> definitions;
    private final List<Message> messages = new ArrayList<>();
    private final List<Step> steps = new ArrayList<>();
    private final Set<String> pages;
    private final int context;
    private int read;
    private int hops;
    private int input;
    private int output;
    private int written;
    private int cached;

    Walk(ArmTools tools, Case asked) {
      this.tools = tools;
      this.caseId = asked.id();
      String given = tools.context(asked.task());
      messages.add(new Prompt(given.isEmpty() ? asked.task() : asked.task() + "\n\n" + given));
      definitions = Stream.concat(tools.tools().stream(), Stream.of(ANSWERING)).toList();
      pages = new HashSet<>(tools.firstPages());
      context = Tokens.of(given);
      read = context;
    }

    Transcript run() {
      Instant start = clock.instant();
      Optional<Transcript> ended =
          context > limits.tokens()
              ? Optional.of(end(Ending.TOKEN_LIMIT, List.of(), Optional.empty()))
              : Optional.empty();
      while (ended.isEmpty()) {
        ended = turn(start);
      }
      return ended.get();
    }

    private Optional<Transcript> turn(Instant start) {
      Duration within = left(start);
      if (!within.isPositive()) {
        return Optional.of(end(Ending.STALLED, List.of(), Optional.empty()));
      }
      Turn turn;
      try {
        turn = model.next(new Conversation(SYSTEM, messages, definitions), within);
      } catch (ModelException e) {
        return Optional.of(
            end(
                left(start).isPositive() ? Ending.MODEL_FAILURE : Ending.STALLED,
                List.of(),
                Optional.of(Optional.ofNullable(e.getMessage()).orElse("no cause given"))));
      }
      input += turn.inputTokens();
      output += turn.outputTokens();
      written += turn.cacheWritten();
      cached += turn.cacheRead();
      if (left(start).isNegative()) {
        return Optional.of(end(Ending.STALLED, List.of(), Optional.empty()));
      }
      messages.add(turn);
      Optional<ToolCall> answer =
          turn.calls().stream().filter(call -> ANSWER.equals(call.tool())).findFirst();
      if (answer.isPresent()) {
        return Optional.of(end(Ending.ANSWERED, named(answer.get()), Optional.empty()));
      }
      return calls(turn).map(ending -> end(ending, List.of(), Optional.empty()));
    }

    private Duration left(Instant start) {
      return Duration.ofSeconds(limits.seconds()).minus(Duration.between(start, clock.instant()));
    }

    private Optional<Ending> calls(Turn turn) {
      if (turn.calls().isEmpty()) {
        if (hops == limits.hops()) {
          return Optional.of(Ending.HOP_LIMIT);
        }
        hops++;
        messages.add(new Prompt(NO_CALL));
        return Optional.empty();
      }
      for (ToolCall call : turn.calls()) {
        if (hops == limits.hops()) {
          return Optional.of(Ending.HOP_LIMIT);
        }
        hops++;
        ToolAnswer answer = tools.answer(call, pages);
        int tokens = Tokens.of(answer.shown());
        if (read + tokens > limits.tokens()) {
          return Optional.of(Ending.TOKEN_LIMIT);
        }
        read += tokens;
        boolean refused = answer.refusal().isPresent();
        steps.add(
            new Step(call, tokens, answer.opened(), refused, refused && tools.lists(call.tool())));
        answer.page().ifPresent(pages::add);
        messages.add(new ToolResult(call.id(), answer.shown()));
      }
      return Optional.empty();
    }

    private Transcript end(Ending ending, List<String> named, Optional<String> cause) {
      return new Transcript(
          caseId,
          tools.arm().arm(),
          tools.arm().variant(),
          context,
          steps,
          hops,
          new Outcome(ending, named, cause),
          new Usage(input, output, written, cached));
    }

    private List<String> named(ToolCall answer) {
      return Arrays.stream(Pages.argument(answer, "ids").split("[\\n;]+"))
          .map(String::strip)
          .filter(id -> !id.isEmpty())
          .map(tools.answerIds()::resolve)
          .distinct()
          .toList();
    }
  }
}
