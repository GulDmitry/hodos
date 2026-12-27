package dev.hodos.nav;

import dev.hodos.core.index.CapabilityLines;
import dev.hodos.core.index.ConcernRule;
import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.IndexShape;
import dev.hodos.core.index.Instructions;
import dev.hodos.core.index.Open;
import dev.hodos.core.index.Shortlist;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.ToolCall;
import dev.hodos.core.nav.ToolDefinition;
import dev.hodos.core.nav.Variant;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ArmTools {

  private static final int HALF_CAP = 4000;
  private static final int SHORTLIST_LINES = 20;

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
    spec.variant()
        .filter(variant -> variant.shapesIndex() && arm != Arm.FLAT)
        .ifPresent(variant -> {
          throw new CaseException(
              "the variant `"
                  + variant.label()
                  + "` shapes the index of the arm `flat` alone, and the key `nav.arms` names"
                  + " `"
                  + arm.label()
                  + "`");
        });
    concernIds(spec, corpus);
    if (arm == Arm.HYBRID && !corpus.dense().get().on()) {
      throw new CaseException(
          "the arm `hybrid` ranks by an embedding model too, and the configuration names none");
    }
    this.spec = spec;
    this.trees = List.copyOf(trees);
    this.indexes = StoreArm.of(arm).map(store -> store.indexes(corpus)).orElse(List.of());
    pages = new Pages(corpus);
    verbs = new VerbTools(spec, trees);
  }

  private static void concernIds(ArmSpec spec, Corpus corpus) {
    if (spec.variant().filter(Variant.CONCERN::equals).isEmpty()) {
      return;
    }
    Set<String> named =
        corpus
            .concerns()
            .orElseThrow(() ->
                new CaseException(
                    "the arm `"
                        + spec.label()
                        + "` reads the concern ids from the key `nav.concern-ids`, which names"
                        + " none"));
    Set<String> held =
        corpus.index().nodes().stream().map(IndexNode::id).collect(Collectors.toSet());
    named.stream()
        .sorted()
        .filter(id -> !held.contains(id))
        .findFirst()
        .ifPresent(id -> {
          throw new CaseException(
              "the key `nav.concern-ids` names `" + id + "`, which no node of the tree carries");
        });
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
      default -> shaped(home(), task);
    };
  }

  private String shaped(Corpus corpus, String task) {
    FlatIndex whole = new FlatIndex(corpus.caps().flatIndexTokens());
    Index index = corpus.index();
    return spec.variant()
        .map(variant -> ofVariant(variant, corpus, whole, task))
        .orElseGet(() -> whole.render(index));
  }

  private static String ofVariant(Variant variant, Corpus corpus, FlatIndex whole, String task) {
    Index index = corpus.index();
    return switch (variant) {
      case IDS -> new FlatIndex(whole.cap(), IndexShape.IDS).render(index);
      case GROUPED -> new FlatIndex(whole.cap(), IndexShape.GROUPED).render(index);
      case TERMS -> new FlatIndex(whole.cap(), IndexShape.TERMS).render(index);
      case CAPABILITY_PREFIX ->
          new FlatIndex(whole.cap(), IndexShape.CAPABILITY_PREFIX).render(index);
      case INDEX_4000 -> new FlatIndex(HALF_CAP).render(index);
      case SHORTLIST -> new Shortlist(index, whole).top(task, SHORTLIST_LINES);
      case SHORTLIST_EXPANDED ->
          new Shortlist(corpus.generated().expanded(index, corpus.tree()), whole)
              .top(task, SHORTLIST_LINES);
      case TWO_LEVEL -> new CapabilityLines(index, whole).all();
      case GENERATED -> whole.render(corpus.generated().served(index, corpus.tree()));
      case CONCERN ->
          whole.render(index.where(node -> corpus.concerns().orElseThrow().contains(node.id())));
      case CONCERN_RULE -> whole.render(index.where(business(corpus.tree())));
      default -> whole.render(index);
    };
  }

  private static Predicate<IndexNode> business(SpecTree tree) {
    Open open = new Open(tree);
    return node -> ConcernRule.business(open.answer(node));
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
