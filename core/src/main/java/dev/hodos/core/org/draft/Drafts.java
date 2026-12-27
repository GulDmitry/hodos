package dev.hodos.core.org.draft;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.org.DraftMarkers;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.DraftJudge;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.SpecFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Asks the model for requirements and keeps those the gates, through the {@link DraftJudge}, do not
 * report, and first those naming an identifier none of their cited facts holds; each refusal names
 * its gate. A kept requirement carries the draft marker until a person accepts it.
 */
public final class Drafts {

  public static final String PAGE = "draft.md";

  private static final String SYSTEM =
      "You draft requirements from facts of code. You invent none.";
  private static final Duration WITHIN = Duration.ofMinutes(5);
  private static final Pattern CITED = Pattern.compile("`([^`]+)`");

  private final Model model;
  private final DraftJudge judge;
  private final SpecFormat format;

  public Drafts(Model model, DraftJudge judge, SpecFormat format) {
    this.model = model;
    this.judge = judge;
    this.format = format;
  }

  public Result draft(DraftRequest request) {
    String answer =
        request.prompts().stream()
            .map(prompt ->
                model
                    .next(new Conversation(SYSTEM, List.of(new Prompt(prompt)), List.of()), WITHIN)
                    .text())
            .collect(Collectors.joining("\n"));
    List<Requirement> parsed = new ArrayList<>();
    List<Refusal> refused = new ArrayList<>();
    format.requirements(answer).stream()
        .map(Drafts::parse)
        .forEach(requirement ->
            Citations.uncited(requirement)
                .ifPresentOrElse(
                    named ->
                        refused.add(
                            new Refusal(
                                requirement.name(),
                                Citations.GATE,
                                "the body names `" + named + "`, no fact it cites")),
                    () -> parsed.add(requirement)));
    List<Finding> findings = judge.judge(render(format, request.capability(), parsed, false));
    List<Requirement> kept = new ArrayList<>();
    for (int at = 0; at < parsed.size(); at++) {
      int first = firstLine(parsed, at);
      int last = at + 1 < parsed.size() ? firstLine(parsed, at + 1) - 1 : Integer.MAX_VALUE;
      Optional<Finding> found =
          findings.stream().filter(each -> each.line() >= first && each.line() <= last).findFirst();
      Requirement requirement = parsed.get(at);
      found.ifPresentOrElse(
          each -> refused.add(new Refusal(requirement.name(), each.gate(), each.message())),
          () -> kept.add(requirement));
    }
    return new Result(kept, refused, format);
  }

  private static Requirement parse(SpecFormat.Requirement block) {
    String name = block.name();
    List<String> cites =
        block
            .body()
            .lines()
            .filter(line -> line.startsWith("Cites:"))
            .flatMap(line -> CITED.matcher(line).results().map(found -> found.group(1)))
            .toList();
    String body =
        String.join("\n", block.body().lines().filter(line -> !line.startsWith("Cites:")).toList())
            .strip();
    return new Requirement(name, body, cites);
  }

  // The judged page leaves out the marker: the gate `evidence` reports a marked draft as
  // unaccepted.
  private static String render(
      SpecFormat format, String capability, List<Requirement> requirements, boolean marked) {
    StringBuilder page = new StringBuilder("# %s draft requirements\n".formatted(capability));
    requirements.forEach(requirement -> {
      page.append('\n').append(format.heading(requirement.name())).append('\n');
      if (marked) {
        page.append(DraftMarkers.DRAFT).append('\n');
      }
      page.append(DraftMarkers.cites(requirement.cites()))
          .append('\n')
          .append(requirement.body().strip())
          .append('\n');
    });
    return page.toString();
  }

  private int firstLine(List<Requirement> requirements, int index) {
    String head = render(format, "x", requirements.subList(0, index), false);
    return (int) head.lines().count() + 2;
  }

  public record Requirement(String name, String body, List<String> cites) {

    public Requirement {
      cites = List.copyOf(cites);
    }
  }

  public record Refusal(String requirement, String gate, String reason) {

    public String text() {
      return "refused `" + requirement + "` by the gate `" + gate + "`: " + reason;
    }
  }

  public record Result(List<Requirement> kept, List<Refusal> refused, SpecFormat format) {

    public Result {
      kept = List.copyOf(kept);
      refused = List.copyOf(refused);
    }

    public String page(String capability) {
      return render(format, capability, kept, true);
    }

    public String page(String capability, String existing) {
      StringBuilder page = new StringBuilder(page(capability));
      format.requirements(existing).stream()
          .filter(found ->
              found.text().lines().noneMatch(line -> DraftMarkers.DRAFT.equals(line.strip())))
          .forEach(found -> page.append('\n').append(found.text().strip()).append('\n'));
      return page.toString();
    }
  }
}
