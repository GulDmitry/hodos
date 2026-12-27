package dev.hodos.nav;

import dev.hodos.core.config.Caps;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.CapabilityLines;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.Reading;
import dev.hodos.core.index.Steering;
import dev.hodos.core.index.Verb;
import dev.hodos.core.index.Verbs;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Variant;
import dev.hodos.core.page.Answer;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class VerbTools {

  private static final String CONTINUE = "continue";
  private static final String TREE = "tree";
  private static final String CAPABILITY = "capability";
  private static final String PREFIX = "spec_";

  private final ArmSpec spec;
  private final List<Corpus> trees;

  VerbTools(ArmSpec spec, List<Corpus> trees) {
    this.spec = spec;
    this.trees = List.copyOf(trees);
  }

  static Optional<Verb> named(String tool) {
    return Arrays.stream(Verb.values())
        .filter(verb -> verb.label().equals(tool) || (PREFIX + verb.label()).equals(tool))
        .findFirst();
  }

  List<ToolDefinition> definitions() {
    return verbs().stream()
        .map(verb ->
            new ToolDefinition(
                name(verb),
                description(verb),
                Stream.of(
                        parameters(verb).stream(),
                        Stream.of(TREE).filter(_ -> varied(Variant.TREE_ARGUMENT)),
                        Stream.of(CONTINUE))
                    .flatMap(each -> each)
                    .toList()))
        .toList();
  }

  Optional<ToolAnswer> answer(ToolCall call) {
    return verbs().stream()
        .filter(each -> name(each).equals(call.tool()))
        .findFirst()
        .map(verb -> {
          String named = varied(Variant.TREE_ARGUMENT) ? Pages.argument(call, TREE) : "";
          return trees.stream()
              .filter(tree -> named.isEmpty() || tree.name().equals(named))
              .findFirst()
              .map(tree -> asked(verb, call, tree))
              .orElseGet(() ->
                  ToolAnswer.refused(
                      "no tree is named `" + named + "`; the trees: " + treeNames()));
        });
  }

  private List<String> parameters(Verb verb) {
    return verb == Verb.INDEX && varied(Variant.TWO_LEVEL)
        ? List.of(CAPABILITY)
        : verb.parameters();
  }

  private boolean varied(Variant variant) {
    return spec.variant().filter(variant::equals).isPresent();
  }

  private List<Verb> verbs() {
    return switch (spec.arm()) {
      case SEARCH, HYBRID -> List.of(Verb.OPEN, Verb.SEARCH);
      case NEIGHBOURS -> List.of(Verb.OPEN, Verb.SEARCH, Verb.NEIGHBOURS);
      case FLAT ->
          varied(Variant.SHORTLIST) || varied(Variant.SHORTLIST_EXPANDED)
              ? List.of(Verb.OPEN, Verb.SEARCH)
              : varied(Variant.TWO_LEVEL) ? List.of(Verb.OPEN, Verb.INDEX) : List.of(Verb.OPEN);
      case TOOLS, MIXED ->
          Arrays.stream(Verb.values())
              .filter(verb -> verb != Verb.INDEX || spec.serves(Variant::index))
              .toList();
      default -> List.of(Verb.OPEN);
    };
  }

  private String name(Verb verb) {
    return varied(Variant.PREFIXED) ? PREFIX + verb.label() : verb.label();
  }

  private String description(Verb verb) {
    if (verb == Verb.INDEX && varied(Variant.TWO_LEVEL)) {
      return "Lists the requirements of one capability, one line each: its id and a one-sentence"
          + " summary. Name the capability in `"
          + CAPABILITY
          + "`, as the capability lines name it. Next: open the ids that fit the task.";
    }
    if (varied(Variant.TREE_ARGUMENT)) {
      return verb.description() + " Name the tree in `" + TREE + "`: " + treeNames() + ".";
    }
    return verb.description()
        + (verb == Verb.OPEN && !spec.serves(Variant::manyIds) ? " Here it takes one id." : "")
        + example(verb)
            .filter(_ -> varied(Variant.DESCRIBED_EXAMPLE))
            .map(call -> " Example: " + call + ".")
            .orElse("");
  }

  private Optional<String> example(Verb verb) {
    Optional<String> parameter = verb.parameters().stream().findFirst();
    return trees.getFirst().index().nodes().stream()
        .filter(node -> node.kind() == NodeKind.REQUIREMENT)
        .min(Comparator.comparing(IndexNode::id))
        .map(node ->
            parameter
                .map(
                    named -> named + "=\"" + ("id".equals(named) ? node.id() : node.title()) + "\"")
                .orElse(""))
        .map(argument -> name(verb) + "(" + argument + ")");
  }

  private String treeNames() {
    return trees.stream().map(Corpus::name).collect(Collectors.joining(", "));
  }

  private ToolAnswer asked(Verb verb, ToolCall call, Corpus tree) {
    if (verb == Verb.INDEX && varied(Variant.TWO_LEVEL)) {
      Answer lines =
          new CapabilityLines(tree.index(), new FlatIndex(tree.caps().flatIndexTokens()))
              .of(Pages.argument(call, CAPABILITY));
      return new ToolAnswer(lines.text(), lines.refusal(), List.of(), Optional.empty());
    }
    Supplier<Dense> dense = spec.arm() == Arm.HYBRID ? tree.dense() : Dense::off;
    Caps caps =
        spec.variant()
            .map(Variant::cap)
            .filter(OptionalInt::isPresent)
            .map(cap -> tree.caps().everyVerbAt(cap.getAsInt()))
            .orElse(tree.caps());
    List<String> given =
        verb == Verb.OPEN && spec.serves(Variant::manyIds)
            ? Arrays.stream(Pages.argument(call, "id").split("[,\\s]+"))
                .filter(id -> !id.isEmpty())
                .toList()
            : verb.parameters().stream().map(name -> Pages.argument(call, name)).toList();
    Answer answer =
        new Steering()
            .steered(
                verb,
                new Verbs(
                        tree.index(),
                        new Reading(tree.tree(), dense),
                        spec.serves(Variant::routeIds) ? caps : caps.routeRequirementsAt(0))
                    .answer(
                        verb,
                        given,
                        Optional.of(Pages.argument(call, CONTINUE)).filter(id -> !id.isEmpty())));
    List<String> opened = verb == Verb.OPEN && answer.refusal().isEmpty() ? given : List.of();
    return new ToolAnswer(answer.text(), answer.refusal(), opened, Optional.empty());
  }
}
