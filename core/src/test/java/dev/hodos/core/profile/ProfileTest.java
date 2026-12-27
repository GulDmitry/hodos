package dev.hodos.core.profile;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class ProfileTest {

  @Test
  void everyRuleKeepsItsListsWhenTheirSourceChanges() {
    List<Column> columns =
        new ArrayList<>(List.of(new Column.Header("Id"), new Column.Position(1)));
    List<Integer> levels = new ArrayList<>(List.of(2));
    List<NodeKind> targets = new ArrayList<>(List.of(NodeKind.DECISION));
    final IdRule id = new IdRule(columns, Optional.empty(), Optional.empty());
    final Selection selection = new Selection("table-row", levels, Optional.empty());
    final FieldRule field =
        new FieldRule(
            "Supersedes", columns, Optional.of(EdgeKind.SUPERSEDES), targets, new TreeMap<>());
    List<FieldRule> fields = new ArrayList<>(List.of(field));
    List<IgnoreRule> ignores =
        new ArrayList<>(
            List.of(
                new IgnoreRule(
                    Optional.of("**/archive/**"),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    List.of(),
                    Optional.empty())));
    List<NodeRule> nodes =
        new ArrayList<>(
            List.of(
                new NodeRule(
                    NodeKind.DECISION,
                    "part",
                    selection,
                    Optional.empty(),
                    id,
                    Optional.empty(),
                    fields)));
    final NodeRule node = nodes.getFirst();
    final Profile profile =
        new Profile(
            "acme",
            List.of(),
            ignores,
            List.of(),
            List.of(),
            nodes,
            new Mentions(List.of(), List.of()),
            List.of());

    columns.clear();
    levels.clear();
    targets.clear();
    fields.clear();
    ignores.clear();
    nodes.clear();

    assertThat(id.column()).containsExactly(new Column.Header("Id"), new Column.Position(1));
    assertThat(selection.levels()).containsExactly(2);
    assertThat(field.column()).hasSize(2);
    assertThat(field.targets()).containsExactly(NodeKind.DECISION);
    assertThat(node.fields()).containsExactly(field);
    assertThat(profile.ignores()).hasSize(1);
    assertThat(profile.nodes()).containsExactly(node);
  }

  @Test
  void profileGivesTheMentionRulesItsCodeNamesUse() {
    MentionRule rule = new MentionRule("[A-Z]+", "id", EdgeKind.MENTIONS, false, List.of());
    Profile profile =
        new Profile(
            "acme",
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            new Mentions(List.of(), List.of(rule)),
            List.of());

    assertThat(profile.codeMentions()).containsExactly(rule);
  }
}
