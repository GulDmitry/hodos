package dev.hodos.nav;

import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.Instructions;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.ToolCall;
import dev.hodos.core.nav.ToolDefinition;
import java.util.List;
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
    Arm arm = spec.arm();
    Corpus corpus = trees.getFirst();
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
    spec.variant()
        .filter(_ -> arm == Arm.RAW || arm == Arm.OWN || arm == Arm.ORACLE)
        .ifPresent(variant -> {
          throw new CaseException(
              "the arm `"
                  + arm.label()
                  + "` takes no variant, and the key `nav.arms` names `"
                  + variant.label()
                  + "`");
        });
    if (arm == Arm.HYBRID && !corpus.dense().get().on()) {
      throw new CaseException(
          "the arm `hybrid` ranks by an embedding model too, and the configuration names none");
    }
    this.spec = spec;
    this.trees = List.copyOf(trees);
    this.indexes = StoreArm.of(arm).map(store -> store.indexes(corpus)).orElse(List.of());
    this.pages = new Pages(corpus);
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

  public String context() {
    return switch (spec.arm()) {
      case RAW -> String.join("\n", pages.documents()) + "\n";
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
      default -> flat(home());
    };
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
