package dev.hodos.nav;

import dev.hodos.core.config.Caps;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.Answer;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.Reading;
import dev.hodos.core.index.Verb;
import dev.hodos.core.index.Verbs;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.ToolCall;
import dev.hodos.core.nav.ToolDefinition;
import dev.hodos.core.nav.Variant;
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
                        verb.parameters().stream(),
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

  private boolean varied(Variant variant) {
    return spec.variant().filter(variant::equals).isPresent();
  }

  private List<Verb> verbs() {
    return switch (spec.arm()) {
      case SEARCH, HYBRID -> List.of(Verb.OPEN, Verb.SEARCH);
      case NEIGHBOURS -> List.of(Verb.OPEN, Verb.SEARCH, Verb.NEIGHBOURS);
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
        new Verbs(
                tree.index(),
                new Reading(tree.tree(), dense),
                spec.serves(Variant::routeIds) ? caps : caps.routeRequirementsAt(0))
            .answer(
                verb,
                given,
                Optional.of(Pages.argument(call, CONTINUE)).filter(id -> !id.isEmpty()));
    List<String> opened = verb == Verb.OPEN && answer.refusal().isEmpty() ? given : List.of();
    return new ToolAnswer(answer.text(), answer.refusal(), opened, Optional.empty());
  }
}
