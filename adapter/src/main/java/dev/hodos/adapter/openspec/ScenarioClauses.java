package dev.hodos.adapter.openspec;

import dev.hodos.adapter.profile.hook.Hook;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Plain;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class ScenarioClauses implements Hook {

  private static final Pattern CLAUSE =
      Pattern.compile("^(GIVEN|WHEN|THEN|AND)\\s+(.*)$", Pattern.DOTALL);
  private static final Pattern INNER = Pattern.compile("\\s+(?=(?:WHEN|THEN|AND)\\s)");
  private static final String KEPT = "\u001F";
  private static final String PATH = "path";
  private static final String AND = "AND";

  @Override
  public String name() {
    return "scenario-clauses";
  }

  @Override
  public Set<NodeKind> kinds() {
    return Set.of();
  }

  @Override
  public Fragment apply(DocumentTree tree, String role, List<Node> nodes) {
    List<Node> requirements =
        nodes.stream().filter(node -> node.kind() == NodeKind.REQUIREMENT).toList();
    return new Fragment(
        nodes.stream()
            .map(node ->
                node.kind() == NodeKind.SCENARIO ? scenario(tree, node, requirements) : node)
            .toList(),
        List.of(),
        List.of());
  }

  private static Node scenario(DocumentTree tree, Node scenario, List<Node> requirements) {
    String path = scenario.fields().getOrDefault(PATH, "");
    CanonicalId id =
        requirements.stream()
            .filter(
                requirement -> path.startsWith(requirement.fields().getOrDefault(PATH, "") + " > "))
            .findFirst()
            .map(requirement ->
                new CanonicalId(requirement.id().value() + "/" + scenario.id().local().orElse("")))
            .orElse(scenario.id());
    SortedMap<String, String> fields = new TreeMap<>(scenario.fields());
    String last = "";
    for (String clause :
        tree.blocks().stream()
            .dropWhile(block -> block.span().firstLine() != scenario.span().firstLine())
            .skip(1)
            .takeWhile(block -> !(block instanceof Heading))
            .filter(ListItem.class::isInstance)
            .map(item -> text((ListItem) item))
            .flatMap(INNER::splitAsStream)
            .map(text -> text.replace(KEPT, " "))
            .toList()) {
      Matcher matcher = CLAUSE.matcher(clause);
      if (matcher.matches()) {
        String rest = matcher.group(2);
        if (AND.equals(matcher.group(1))) {
          fields.computeIfPresent(last, (_, before) -> before + "\n" + rest);
        } else {
          last = matcher.group(1).toLowerCase(Locale.ROOT);
          fields.put(last, rest);
        }
      }
    }
    return new Node(id, scenario.kind(), scenario.layer(), scenario.span(), fields);
  }

  private static String text(ListItem item) {
    return item.blocks().stream()
        .filter(Passage.class::isInstance)
        .map(passage ->
            Plain.text(
                ((Passage) passage)
                    .inlines().stream()
                        .map(inline ->
                            inline instanceof Code code
                                ? new Text(
                                    "`" + INNER.matcher(code.text()).replaceAll(KEPT) + "`",
                                    code.span())
                                : inline)
                        .toList()))
        .collect(Collectors.joining("\n"));
  }
}
