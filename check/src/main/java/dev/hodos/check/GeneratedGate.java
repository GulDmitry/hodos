package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.render.Generated;
import dev.hodos.core.org.render.Limits;
import dev.hodos.core.org.render.OrgPages;
import dev.hodos.core.org.render.Page;
import dev.hodos.core.port.SpecFormat;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Compares each committed generated page with the render of this tree. A page whose sources changed
 * is stale; one whose sources are the same but whose text is not was edited by hand. A page without
 * the generator's header is a person's and is never compared.
 */
public final class GeneratedGate implements Gate {

  private static final String ID = "generated";
  private static final Pattern ROW = Pattern.compile("^\\| `(#[^`]+)` \\|", Pattern.MULTILINE);

  private final Limits limits;
  private final Fragment references;
  private final String out;
  private final SpecFormat format;

  public GeneratedGate(Limits limits, Fragment references, String out, SpecFormat format) {
    this.limits = limits;
    this.references = references;
    this.out = out;
    this.format = format;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    Graph graph = tree.graph();
    if (graph.nodes().stream()
        .noneMatch(
            node -> node.kind() == NodeKind.CONTAINER || node.kind() == NodeKind.REPOSITORY)) {
      return new GateResult(
          List.of(), List.of("the tree holds no organization, so no generated page was compared"));
    }
    Generated generated = new OrgPages(limits, format).generate(graph, references);
    Map<String, Page> planned = new TreeMap<>();
    generated.pages().forEach(page -> planned.put(out + "/" + page.path(), page));
    List<Finding> found = new ArrayList<>();
    planned.forEach((path, page) -> compare(tree, path, page).ifPresent(found::add));
    committed(tree).stream()
        .filter(path -> !planned.containsKey(path))
        .forEach(path ->
            found.add(
                new Finding(
                    ID,
                    path,
                    1,
                    "generated-stale: no fact of this tree holds the page; run `hodos org"
                        + " generate`")));
    found.sort(Comparator.comparing(Finding::path));
    return GateResult.of(found);
  }

  private Optional<Finding> compare(SpecTree tree, String path, Page page) {
    Optional<String> text = tree.text(path);
    if (text.isEmpty()) {
      return Optional.of(
          new Finding(
              ID,
              path,
              1,
              "generated-stale: the page is not committed; run `hodos org" + " generate`"));
    }
    String first = text.get().lines().findFirst().orElse("");
    if (!Page.isGenerated(first) || text.get().equals(page.text())) {
      return Optional.empty();
    }
    if (first.equals(page.text().lines().findFirst().orElse(""))) {
      return Optional.of(
          new Finding(
              ID,
              path,
              1,
              "generated-edited: the text differs from the render of its unchanged sources;"
                  + " change the code or the model, or remove the header to own the page"));
    }
    return Optional.of(
        new Finding(
            ID,
            path,
            1,
            "generated-stale: "
                + difference(text.get(), page.body())
                + "; run `hodos org generate`"));
  }

  private static String difference(String committed, String rendered) {
    Set<String> before = facts(committed);
    Set<String> after = facts(rendered);
    Optional<String> gone = before.stream().filter(fact -> !after.contains(fact)).findFirst();
    if (gone.isPresent()) {
      return "fact `" + gone.get() + "` is no longer read from the code";
    }
    return after.stream()
        .filter(fact -> !before.contains(fact))
        .findFirst()
        .map(fact -> "fact `" + fact + "` is read from the code and not on the page")
        .orElse("the sources of the page changed");
  }

  private static Set<String> facts(String text) {
    Set<String> facts = new TreeSet<>();
    Matcher row = ROW.matcher(text);
    while (row.find()) {
      facts.add(row.group(1));
    }
    return facts;
  }

  private List<String> committed(SpecTree tree) {
    return tree.graph().nodes().stream()
        .filter(node -> node.kind() == NodeKind.DOCUMENT)
        .map(node -> node.span().file())
        .filter(file -> file.startsWith(out + "/"))
        .filter(file -> tree.text(file).filter(GeneratedGate::generated).isPresent())
        .distinct()
        .toList();
  }

  private static boolean generated(String text) {
    return Page.isGenerated(text.lines().findFirst().orElse(""));
  }
}
