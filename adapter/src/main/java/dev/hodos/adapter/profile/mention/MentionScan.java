package dev.hodos.adapter.profile.mention;

import com.google.re2j.Matcher;
import com.google.re2j.Pattern;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Reference;
import dev.hodos.core.graph.Span;
import dev.hodos.core.profile.MentionRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.core.tree.FrontMatter;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Inline;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Table;
import dev.hodos.core.tree.Text;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class MentionScan {

  private final List<Alternation> alternations;

  MentionScan(Profile profile) {
    alternations =
        profile.mentions().text().stream()
            .collect(
                Collectors.groupingBy(
                    MentionRule::namespace, LinkedHashMap::new, Collectors.toList()))
            .values()
            .stream()
            .map(Alternation::new)
            .toList();
  }

  List<Reference> references(DocumentTree tree, List<Node> nodes, MentionPlace place) {
    CanonicalId document = new CanonicalId(tree.file());
    return texts(tree.blocks().stream())
        .flatMap(text -> scan(text, innermost(text.span(), nodes).orElse(document), place))
        .toList();
  }

  List<Reference> references(List<Inline> inlines, CanonicalId from, MentionPlace place) {
    return inlines(inlines.stream()).flatMap(text -> scan(text, from, place)).toList();
  }

  Edge dated(Edge edge) {
    return alternations.stream()
        .flatMap(alternation -> alternation.date(edge.text()).stream())
        .findFirst()
        .map(date -> edge.attributed(Edge.DATED, date))
        .orElse(edge);
  }

  private Stream<Reference> scan(Text text, CanonicalId from, MentionPlace place) {
    return alternations.stream()
        .flatMap(alternation -> alternation.references(text, from, place).stream())
        .filter(reference ->
            from.local()
                .filter(local ->
                    local.equals(reference.name())
                        || local.equals(reference.namespace() + ":" + reference.name()))
                .isEmpty());
  }

  private static Optional<CanonicalId> innermost(Span span, List<Node> nodes) {
    return nodes.stream()
        .filter(node -> node.span().firstLine() <= span.firstLine())
        .filter(node -> node.span().lastLine() >= span.firstLine())
        .min(
            Comparator.comparingInt((Node node) -> node.span().lastLine() - node.span().firstLine())
                .thenComparing(Node::id))
        .map(Node::id);
  }

  private static Stream<Text> texts(Stream<Block> blocks) {
    return blocks.flatMap(block ->
        switch (block) {
          case Passage passage -> inlines(passage.inlines().stream());
          case Heading heading -> inlines(heading.inlines().stream());
          case Table table -> cells(table);
          case ListItem item -> texts(item.blocks().stream());
          case FencedBlock _, FrontMatter _ -> Stream.empty();
          case null -> Stream.empty();
        });
  }

  private static Stream<Text> cells(Table table) {
    return Stream.concat(Stream.of(table.head()), table.rows().stream())
        .flatMap(row -> row.cells().stream())
        .flatMap((Cell cell) -> inlines(cell.inlines().stream()));
  }

  private static Stream<Text> inlines(Stream<Inline> inlines) {
    return inlines.flatMap(inline ->
        switch (inline) {
          case Text text -> Stream.of(text);
          case Link link -> inlines(link.inlines().stream());
          case Code _ -> Stream.empty();
          case null -> Stream.empty();
        });
  }

  private static final class Alternation {

    private static final String BY_PREFIX = "by-prefix";
    private static final Pattern OPENER = Pattern.compile("\\(\\?P?<([A-Za-z][A-Za-z0-9_]*)>");

    private final List<MentionRule> rules;
    private final Pattern pattern;

    Alternation(List<MentionRule> rules) {
      this.rules = List.copyOf(rules);
      List<String> alternatives = new ArrayList<>();
      for (int i = 0; i < rules.size(); i++) {
        alternatives.add("(?P<rule_" + i + ">" + renamed(rules.get(i).pattern(), i) + ")");
      }
      pattern = Pattern.compile(String.join("|", alternatives));
    }

    List<Reference> references(Text text, CanonicalId from, MentionPlace place) {
      List<Reference> references = new ArrayList<>();
      Matcher matcher = pattern.matcher(text.text());
      while (matcher.find()) {
        if (bounded(text.text(), matcher.start(), matcher.end())) {
          int rule = matched(matcher);
          references.addAll(references(matcher, rule, text, from, place));
        }
      }
      return references;
    }

    private List<Reference> references(
        Matcher matcher, int index, Text text, CanonicalId from, MentionPlace place) {
      MentionRule rule = rules.get(index);
      boolean byPrefix = BY_PREFIX.equals(rule.namespace());
      Optional<String> prefix = group(matcher, "prefix", index);
      String first =
          byPrefix
              ? prefix.orElse("") + group(matcher, "n", index).orElse("")
              : group(matcher, "id", index).orElse("");
      Optional<String> last = group(matcher, "to", index);
      String namespace =
          byPrefix ? prefix.map(place.prefixes()::get).orElse(BY_PREFIX) : rule.namespace();
      List<String> names = rule.expand() ? Ranges.expand(first, last) : List.of(first);
      return names.stream()
          .map(name ->
              new Reference(
                  from,
                  rule.edge(),
                  namespace,
                  place.scope(),
                  group(matcher, "qualifier", index),
                  name,
                  text.span(),
                  matcher.group()))
          .toList();
    }

    Optional<String> date(String written) {
      Matcher matcher = pattern.matcher(written);
      return matcher.matches() ? group(matcher, "date", matched(matcher)) : Optional.empty();
    }

    private int matched(Matcher matcher) {
      int index = 0;
      while (matcher.group("rule_" + index) == null) {
        index++;
      }
      return index;
    }

    private Optional<String> group(Matcher matcher, String name, int index) {
      String renamed = name + "_" + index;
      return pattern.namedGroups().containsKey(renamed)
          ? Optional.ofNullable(matcher.group(renamed))
          : Optional.empty();
    }

    private static boolean bounded(String text, int start, int end) {
      boolean openBefore =
          start == 0
              || !Character.isLetterOrDigit(text.charAt(start))
              || !Character.isLetterOrDigit(text.charAt(start - 1));
      boolean openAfter =
          end == text.length()
              || !Character.isLetterOrDigit(text.charAt(end - 1))
              || !Character.isLetterOrDigit(text.charAt(end));
      return openBefore && openAfter;
    }

    private static String renamed(String written, int index) {
      return OPENER.matcher(written).replaceAll("(?P<$1_" + index + ">");
    }
  }
}
