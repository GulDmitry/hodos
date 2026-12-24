package dev.hodos.nav;

import dev.hodos.core.index.Answer;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.Reading;
import dev.hodos.core.index.Verb;
import dev.hodos.core.index.Verbs;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.ToolCall;
import dev.hodos.core.nav.ToolDefinition;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ArmTools {

  private static final String CONTINUE = "continue";

  private final Arm arm;
  private final Corpus corpus;
  private final Pages pages;

  public ArmTools(Arm arm, Corpus corpus) {
    if (arm == Arm.OWN && corpus.indexPage().isEmpty()) {
      throw new CaseException(
          "the arm `own` reads the tree's own index, and the key `index` names none");
    }
    corpus
        .indexPage()
        .filter(page -> arm == Arm.OWN && corpus.tree().text(page).isEmpty())
        .ifPresent(page -> {
          throw new CaseException(
              "the arm `own` reads the index page `" + page + "`, which the tree does not hold");
        });
    if (arm == Arm.HYBRID && !corpus.dense().get().on()) {
      throw new CaseException(
          "the arm `hybrid` ranks by an embedding model too, and the configuration names none");
    }
    this.arm = arm;
    this.corpus = corpus;
    this.pages = new Pages(corpus);
  }

  public Arm arm() {
    return arm;
  }

  public Set<String> ids() {
    return corpus.index().nodes().stream().map(IndexNode::id).collect(Collectors.toSet());
  }

  public List<ToolDefinition> tools() {
    return switch (arm) {
      case RAW -> Pages.rawTools();
      case OWN -> Pages.linkTools();
      default ->
          verbs().stream()
              .map(verb ->
                  new ToolDefinition(
                      verb.label(),
                      verb.description(),
                      Stream.concat(verb.parameters().stream(), Stream.of(CONTINUE)).toList()))
              .toList();
    };
  }

  public String context() {
    return switch (arm) {
      case RAW -> String.join("\n", pages.documents()) + "\n";
      case OWN -> pages.page(corpus.indexPage().orElseThrow());
      case ORACLE -> "";
      default -> new FlatIndex(corpus.caps().flatIndexTokens()).render(corpus.index());
    };
  }

  public Set<String> firstPages() {
    return corpus.indexPage().filter(_ -> arm == Arm.OWN).map(Set::of).orElse(Set.of());
  }

  ToolAnswer answer(ToolCall call, Set<String> opened) {
    Optional<ToolAnswer> answer =
        switch (arm) {
          case RAW -> pages.raw(call);
          case OWN -> pages.linked(call, opened);
          default -> verb(call);
        };
    return answer.orElseGet(() ->
        ToolAnswer.refused(
            "the tool `"
                + call.tool()
                + "` is not one of this arm's: "
                + tools().stream().map(ToolDefinition::name).collect(Collectors.joining(", "))));
  }

  private List<Verb> verbs() {
    return switch (arm) {
      case SEARCH, HYBRID -> List.of(Verb.OPEN, Verb.SEARCH);
      case NEIGHBOURS -> List.of(Verb.OPEN, Verb.SEARCH, Verb.NEIGHBOURS);
      default -> List.of(Verb.OPEN);
    };
  }

  private Optional<ToolAnswer> verb(ToolCall call) {
    return verbs().stream()
        .filter(each -> each.label().equals(call.tool()))
        .findFirst()
        .map(verb -> asked(verb, call));
  }

  private Dense dense() {
    return arm == Arm.HYBRID ? corpus.dense().get() : Dense.off();
  }

  private ToolAnswer asked(Verb verb, ToolCall call) {
    Answer answer =
        new Verbs(corpus.index(), new Reading(corpus.tree(), this::dense), corpus.caps())
            .answer(
                verb,
                verb.parameters().stream().map(name -> Pages.argument(call, name)).toList(),
                Optional.of(Pages.argument(call, CONTINUE)).filter(id -> !id.isEmpty()));
    List<String> opened =
        verb == Verb.OPEN && answer.refusal().isEmpty()
            ? List.of(Pages.argument(call, "id"))
            : List.of();
    return new ToolAnswer(answer.text(), answer.refusal(), opened, Optional.empty());
  }
}
