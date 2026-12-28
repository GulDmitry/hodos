package dev.hodos.nav;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.Instructions;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ArmTools {

  private final ArmSpec spec;
  private final List<Corpus> trees;
  private final List<Corpus> indexes;
  private final Pages pages;
  private final VerbTools verbs;

  public ArmTools(ArmSpec spec, List<Corpus> trees) {
    Corpus corpus = trees.getFirst();
    ArmChecks.require(spec, corpus);
    this.spec = spec;
    this.trees = List.copyOf(trees);
    this.indexes = StoreArm.of(spec.arm()).map(store -> store.indexes(corpus)).orElse(List.of());
    pages = new Pages(corpus);
    verbs = new VerbTools(spec, trees);
  }

  public ArmSpec arm() {
    return spec;
  }

  boolean lists(String tool) {
    return tools().stream().anyMatch(definition -> definition.name().equals(tool));
  }

  public Set<String> ids() {
    return home().index().nodes().stream().map(IndexNode::id).collect(Collectors.toSet());
  }

  public List<ToolDefinition> tools() {
    return switch (spec.arm()) {
      case RAW -> Pages.rawTools();
      case OWN -> Pages.linkTools();
      case MIXED -> Stream.concat(Pages.rawTools().stream(), verbs.definitions().stream()).toList();
      default -> verbs.definitions();
    };
  }

  public String context(String task) {
    return switch (spec.arm()) {
      case RAW -> String.join("\n", pages.documents()) + "\n" + idShape();
      case OWN -> pages.page(home().indexPage().orElseThrow());
      case ORACLE -> "";
      case TOOLS, MIXED ->
          spec.variant()
              .map(variant ->
                  switch (variant) {
                    case INSTRUCTED -> new Instructions(home().name()).of(home().index());
                    case ENTRY_LINE -> new Instructions(home().name()).entryLine();
                    default -> "";
                  })
              .orElse("");
      case ONE_INDEX, TWO_LAYERS, PER_CONTEXT ->
          indexes.stream()
              .map(each -> "Index " + each.name() + ":\n" + flat(each))
              .collect(Collectors.joining("\n"));
      default -> VariantIndex.shaped(spec, home(), task);
    };
  }

  String resolve(String entry) {
    Set<String> ids = ids();
    if (ids.contains(entry)) {
      return entry;
    }
    String wanted = titleForm(entry.replaceFirst("^\\S*#(?:\\w+:)?", ""));
    return home().index().nodes().stream()
        .filter(node -> node.kind() == NodeKind.REQUIREMENT)
        .filter(node -> titleForm(node.title()).equals(wanted))
        .map(IndexNode::id)
        .findFirst()
        .orElse(entry);
  }

  private static String titleForm(String text) {
    return text.toLowerCase(Locale.ROOT).replaceAll("[\\s-]+", " ").strip();
  }

  private String idShape() {
    return home().index().nodes().stream()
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

  private static String flat(Corpus corpus) {
    return new FlatIndex(corpus.caps().flatIndexTokens()).render(corpus.index());
  }

  public Set<String> firstPages() {
    return home().indexPage().filter(_ -> spec.arm() == Arm.OWN).map(Set::of).orElse(Set.of());
  }

  ToolAnswer answer(ToolCall call, Set<String> opened) {
    Optional<ToolAnswer> answer =
        switch (spec.arm()) {
          case RAW -> pages.raw(call);
          case OWN -> pages.linked(call, opened);
          case MIXED -> pages.raw(call).or(() -> verbs.answer(call));
          default -> verbs.answer(call);
        };
    return answer.orElseGet(() ->
        ToolAnswer.refused(
            "the tool `"
                + call.tool()
                + "` is not one of this arm's: "
                + tools().stream().map(ToolDefinition::name).collect(Collectors.joining(", "))));
  }

  private Corpus home() {
    return trees.getFirst();
  }
}
