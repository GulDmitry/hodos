package dev.hodos.adapter.profile.mention;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.markdown.DocumentTreeBuilder;
import dev.hodos.adapter.profile.load.ProfileLoader;
import dev.hodos.adapter.profile.load.Scopes;
import dev.hodos.adapter.profile.node.NodeRules;
import dev.hodos.adapter.profile.node.Ruled;
import dev.hodos.adapter.profile.role.FileRole;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Resolver;
import dev.hodos.core.graph.ScopeGraph;
import dev.hodos.core.graph.Span;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.tree.DocumentTree;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FieldTablesTest {

  @TempDir private Path root;

  @Test
  void supersedesFieldGivesOneEdgeCarryingItsPrecedence() throws IOException {
    Profile profile =
        new ProfileLoader()
            .load(
                Files.writeString(
                    root.resolve("profile.yml"),
                    """
                    {profile: acme, version: 1, schema: hodos-profile/1,
                    files: [{id: part, glob: '*/*.md'}], scopes: {corpus: {},
                    folder: {parent: corpus, from: directory}},
                    namespaces: {decision: {declared-in: folder, reach: corpus},
                    requirement: {declared-in: folder, reach: corpus}},
                    nodes: [{kind: rule, in: part, select: table-row, id: {column: 1}},
                    {kind: decision, in: part, select: field-table,
                    id: {heading-pattern: '^(?P<id>D\\d+)\\b'}, namespace: decision,
                    fields: {Supersedes: {edge: supersedes, targets: decision,
                    attrs: {precedence: newer-wins}}}}, {kind: requirement, in: part,
                    select: table-row, id: {column: Id, pattern: '^R\\d+$'},
                    namespace: requirement}], mentions: [{pattern: '(?P<id>D\\d+)',
                    namespace: decision, edge: mentions}, {pattern: '(?P<id>R\\d+)',
                    namespace: requirement, edge: mentions}]}
                    """));
    NodeRules rules = new NodeRules(profile);
    DocumentTree tree =
        new DocumentTreeBuilder()
            .read(
                "billing/05-decisions.md",
                """
                ## D3 Refunds are paid twice

                | Field | Value |
                |-------|-------|
                | Status | replaced by D7 |

                ## D7 Refunds are paid once

                | Field | Value |
                |-------|-------|
                | Supersedes | D3 |
                """);

    FileRole part = new FileRole("part", new TreeMap<>());
    Ruled ruled = rules.ruled(tree, part);

    assertThat(
            new FieldTables(profile)
                .edges(
                    tree,
                    ruled.built(),
                    ruled.nodes(),
                    new Resolver(
                        new ScopeGraph(
                            new Scopes(profile).chain("billing/05-decisions.md", "part", Map.of()),
                            rules.declarations(tree, part, ruled.built(), ruled.nodes()))),
                    new MentionPlace("billing", Map.of()))
                .facts())
        .isEqualTo(
            new Fragment(
                List.of(),
                List.of(
                    new Edge(
                        CanonicalId.namespaced("billing", "decision", "D7"),
                        EdgeKind.SUPERSEDES,
                        CanonicalId.namespaced("billing", "decision", "D3"),
                        new Span("billing/05-decisions.md", 11, 11),
                        "D3",
                        "D3",
                        true,
                        new TreeMap<>(Map.of("precedence", "newer-wins")))),
                List.of()));
  }

  @Test
  void idOfKindOutsideTheTargetsGivesNoEdgeAndOneDiagnostic() throws IOException {
    Profile profile =
        new ProfileLoader()
            .load(
                Files.writeString(
                    root.resolve("profile.yml"),
                    """
                    {profile: acme, version: 1, schema: hodos-profile/1,
                    files: [{id: part, glob: '*/*.md'}], scopes: {corpus: {},
                    folder: {parent: corpus, from: directory}},
                    namespaces: {decision: {declared-in: folder, reach: corpus},
                    requirement: {declared-in: folder, reach: corpus}},
                    nodes: [{kind: rule, in: part, select: table-row, id: {column: 1}},
                    {kind: decision, in: part, select: field-table,
                    id: {heading-pattern: '^(?P<id>D\\d+)\\b'}, namespace: decision,
                    fields: {Supersedes: {edge: supersedes, targets: decision,
                    attrs: {precedence: newer-wins}}}}, {kind: requirement, in: part,
                    select: table-row, id: {column: Id, pattern: '^R\\d+$'},
                    namespace: requirement}], mentions: [{pattern: '(?P<id>D\\d+)',
                    namespace: decision, edge: mentions}, {pattern: '(?P<id>R\\d+)',
                    namespace: requirement, edge: mentions}]}
                    """));
    NodeRules rules = new NodeRules(profile);
    DocumentTree tree =
        new DocumentTreeBuilder()
            .read(
                "orders/05-decisions.md",
                """
                ## D7 Refunds are paid once

                | Field | Value |
                |-------|-------|
                | Supersedes | R12 |

                ## Rules

                | Id | Rule |
                |----|------|
                | R12 | A refund is paid once |
                """);

    FileRole part = new FileRole("part", new TreeMap<>());
    Ruled ruled = rules.ruled(tree, part);

    assertThat(
            new FieldTables(profile)
                .edges(
                    tree,
                    ruled.built(),
                    ruled.nodes(),
                    new Resolver(
                        new ScopeGraph(
                            new Scopes(profile).chain("orders/05-decisions.md", "part", Map.of()),
                            rules.declarations(tree, part, ruled.built(), ruled.nodes()))),
                    new MentionPlace("orders", Map.of()))
                .facts())
        .isEqualTo(
            new Fragment(
                List.of(),
                List.of(),
                List.of(
                    new Diagnostic(
                        "field-target",
                        "Supersedes names R12 outside its targets",
                        List.of(new Span("orders/05-decisions.md", 5, 5))))));
  }

  @Test
  void fieldHoldingThreeIdsGivesThreeEdgesEachWithItsSpan() throws IOException {
    Profile profile =
        new ProfileLoader()
            .load(
                Files.writeString(
                    root.resolve("profile.yml"),
                    """
                    {profile: acme, version: 1, schema: hodos-profile/1,
                    files: [{id: part, glob: '*/*.md'}], scopes: {corpus: {},
                    folder: {parent: corpus, from: directory}},
                    namespaces: {decision: {declared-in: folder, reach: corpus},
                    requirement: {declared-in: folder, reach: corpus}},
                    nodes: [{kind: rule, in: part, select: table-row, id: {column: 1}},
                    {kind: decision, in: part, select: field-table,
                    id: {heading-pattern: '^(?P<id>D\\d+)\\b'}, namespace: decision,
                    fields: {Supersedes: {edge: supersedes, targets: decision,
                    attrs: {precedence: newer-wins}}}}, {kind: requirement, in: part,
                    select: table-row, id: {column: Id, pattern: '^R\\d+$'},
                    namespace: requirement}], mentions: [{pattern: '(?P<id>D\\d+)',
                    namespace: decision, edge: mentions}, {pattern: '(?P<id>R\\d+)',
                    namespace: requirement, edge: mentions}]}
                    """));
    NodeRules rules = new NodeRules(profile);
    DocumentTree tree =
        new DocumentTreeBuilder()
            .read(
                "shipping/05-decisions.md",
                """
                ## D7 Refunds are paid once

                | Field | Value |
                |-------|-------|
                | Supersedes | D3, D4 and D5 |
                """);

    FileRole part = new FileRole("part", new TreeMap<>());
    Ruled ruled = rules.ruled(tree, part);

    assertThat(
            new FieldTables(profile)
                .edges(
                    tree,
                    ruled.built(),
                    ruled.nodes(),
                    new Resolver(
                        new ScopeGraph(
                            new Scopes(profile).chain("shipping/05-decisions.md", "part", Map.of()),
                            rules.declarations(tree, part, ruled.built(), ruled.nodes()))),
                    new MentionPlace("shipping", Map.of()))
                .facts()
                .edges())
        .extracting(Edge::kind, Edge::reference, Edge::span)
        .containsExactly(
            tuple(EdgeKind.SUPERSEDES, "D3", new Span("shipping/05-decisions.md", 5, 5)),
            tuple(EdgeKind.SUPERSEDES, "D4", new Span("shipping/05-decisions.md", 5, 5)),
            tuple(EdgeKind.SUPERSEDES, "D5", new Span("shipping/05-decisions.md", 5, 5)));
  }

  @Test
  void fieldNamingIdNoNodeDeclaresKeepsItsEdgeUnresolvedAndIsOneDanglingReference()
      throws IOException {
    Profile profile =
        new ProfileLoader()
            .load(
                Files.writeString(
                    root.resolve("profile.yml"),
                    """
                    {profile: acme, version: 1, schema: hodos-profile/1,
                    files: [{id: part, glob: '*/*.md'}], scopes: {corpus: {},
                    folder: {parent: corpus, from: directory}},
                    namespaces: {decision: {declared-in: folder, reach: corpus},
                    requirement: {declared-in: folder, reach: corpus}},
                    nodes: [{kind: rule, in: part, select: table-row, id: {column: 1}},
                    {kind: decision, in: part, select: field-table,
                    id: {heading-pattern: '^(?P<id>D\\d+)\\b'}, namespace: decision,
                    fields: {Supersedes: {edge: supersedes, targets: decision,
                    attrs: {precedence: newer-wins}}}}, {kind: requirement, in: part,
                    select: table-row, id: {column: Id, pattern: '^R\\d+$'},
                    namespace: requirement}], mentions: [{pattern: '(?P<id>D\\d+)',
                    namespace: decision, edge: mentions}, {pattern: '(?P<id>R\\d+)',
                    namespace: requirement, edge: mentions}]}
                    """));
    NodeRules rules = new NodeRules(profile);
    DocumentTree tree =
        new DocumentTreeBuilder()
            .read(
                "returns/05-decisions.md",
                """
                ## D7 Refunds are paid once

                | Field | Value |
                |-------|-------|
                | Supersedes | D1 |
                """);

    FileRole part = new FileRole("part", new TreeMap<>());
    Ruled ruled = rules.ruled(tree, part);

    assertThat(
            new FieldTables(profile)
                .edges(
                    tree,
                    ruled.built(),
                    ruled.nodes(),
                    new Resolver(
                        new ScopeGraph(
                            new Scopes(profile).chain("returns/05-decisions.md", "part", Map.of()),
                            rules.declarations(tree, part, ruled.built(), ruled.nodes()))),
                    new MentionPlace("returns", Map.of()))
                .facts())
        .extracting(Fragment::edges, Fragment::diagnostics)
        .containsExactly(
            List.of(
                new Edge(
                    CanonicalId.namespaced("returns", "decision", "D7"),
                    EdgeKind.SUPERSEDES,
                    CanonicalId.namespaced("returns", "decision", "D1"),
                    new Span("returns/05-decisions.md", 5, 5),
                    "D1",
                    "D1",
                    false,
                    new TreeMap<>(Map.of("precedence", "newer-wins")))),
            List.of(
                new Diagnostic(
                    "dangling-reference",
                    "D1",
                    List.of(new Span("returns/05-decisions.md", 5, 5)))));
  }
}
