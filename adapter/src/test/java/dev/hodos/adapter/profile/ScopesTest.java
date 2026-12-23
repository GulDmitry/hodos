package dev.hodos.adapter.profile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.markdown.DocumentTreeBuilder;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Declaration;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Scope;
import dev.hodos.core.graph.Span;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScopesTest {

  @TempDir private Path root;

  @Test
  void twoFoldersDeclaringSectionSevenGiveTwoNodesAndNoDuplicate() throws IOException {
    NodeRules rules =
        new NodeRules(
            new ProfileLoader()
                .load(
                    Files.writeString(
                        root.resolve("profile.yml"),
                        """
                        {profile: acme, version: 1, schema: hodos-profile/1,
                        files: [{id: delta, glob: '*/deltas/*.md'}, {id: part,
                        glob: '*/*.md'}], scopes: {corpus: {}, folder: {parent: corpus,
                        from: directory}, delta: {parent: folder, from: file(delta),
                        export: false}}, namespaces: {section: {declared-in: folder,
                        reach: folder}, local: {declared-in: delta, reach: folder}},
                        nodes: [{kind: section, in: part, select: heading, levels: [2],
                        pattern: '^(?P<id>\\d+)\\.\\s+(?P<title>.+)$', namespace: section},
                        {kind: test, in: delta, select: table-row, id: {column: 1},
                        namespace: local}]}
                        """)));
    DocumentTreeBuilder trees = new DocumentTreeBuilder();
    FileRole part = new FileRole("part", Map.of());

    Graph graph =
        new GraphBuilder()
            .add(
                new Fragment(
                    rules.nodes(trees.read("billing/02-orders.md", "## 7. Refunds\n"), part),
                    List.of(),
                    List.of()))
            .add(
                new Fragment(
                    rules.nodes(trees.read("shipping/01-parcels.md", "## 7. Parcels\n"), part),
                    List.of(),
                    List.of()))
            .build();

    assertThat(graph.nodes())
        .extracting(Node::id)
        .containsExactly(
            CanonicalId.namespaced("billing", "section", "7"),
            CanonicalId.namespaced("shipping", "section", "7"));
    assertThat(graph.diagnostics()).isEmpty();
  }

  @Test
  void twoNamespacesDeclaringOneIdInOneFolderGiveTwoNodesAndNoDuplicate() throws IOException {
    NodeRules rules =
        new NodeRules(
            new ProfileLoader()
                .load(
                    Files.writeString(
                        root.resolve("profile.yml"),
                        """
                        {profile: acme, version: 1, schema: hodos-profile/1,
                        files: [{id: part, glob: '*/*.md'}], scopes: {corpus: {},
                        folder: {parent: corpus, from: directory}},
                        namespaces: {section: {declared-in: folder, reach: folder},
                        clause: {declared-in: folder, reach: folder}}, nodes: [{kind: section,
                        in: part, select: heading, levels: [2],
                        pattern: '^(?P<id>\\d+)\\.\\s+(?P<title>.+)$', namespace: section},
                        {kind: requirement, in: part, select: table-row, id: {column: 1},
                        namespace: clause}]}
                        """)));

    Graph graph =
        new GraphBuilder()
            .add(
                new Fragment(
                    rules.nodes(
                        new DocumentTreeBuilder()
                            .read(
                                "billing/02-orders.md", "## 7. Refunds\n\n| Id |\n|----|\n| 7 |\n"),
                        new FileRole("part", Map.of())),
                    List.of(),
                    List.of()))
            .build();

    assertThat(graph.nodes())
        .extracting(Node::id)
        .containsExactly(
            CanonicalId.namespaced("billing", "clause", "7"),
            CanonicalId.namespaced("billing", "section", "7"));
    assertThat(graph.diagnostics()).isEmpty();
  }

  @Test
  void oneFolderDeclaringSectionSevenTwiceGivesOneDuplicateNamingBothSpans() throws IOException {
    NodeRules rules =
        new NodeRules(
            new ProfileLoader()
                .load(
                    Files.writeString(
                        root.resolve("profile.yml"),
                        """
                        {profile: acme, version: 1, schema: hodos-profile/1,
                        files: [{id: delta, glob: '*/deltas/*.md'}, {id: part,
                        glob: '*/*.md'}], scopes: {corpus: {}, folder: {parent: corpus,
                        from: directory}, delta: {parent: folder, from: file(delta),
                        export: false}}, namespaces: {section: {declared-in: folder,
                        reach: folder}, local: {declared-in: delta, reach: folder}},
                        nodes: [{kind: section, in: part, select: heading, levels: [2],
                        pattern: '^(?P<id>\\d+)\\.\\s+(?P<title>.+)$', namespace: section},
                        {kind: test, in: delta, select: table-row, id: {column: 1},
                        namespace: local}]}
                        """)));
    FileRole part = new FileRole("part", Map.of());
    DocumentTreeBuilder trees = new DocumentTreeBuilder();

    Graph graph =
        new GraphBuilder()
            .add(
                new Fragment(
                    rules.nodes(trees.read("billing/04-returns.md", "## 7. Returns\n"), part),
                    List.of(),
                    List.of()))
            .add(
                new Fragment(
                    rules.nodes(trees.read("billing/02-orders.md", "## 7. Refunds\n"), part),
                    List.of(),
                    List.of()))
            .build();

    assertThat(graph.diagnostics())
        .containsExactly(
            new Diagnostic(
                "duplicate-id",
                "billing#section:7",
                List.of(
                    new Span("billing/02-orders.md", 1, 1),
                    new Span("billing/04-returns.md", 1, 1))));
  }

  @Test
  void deltaFileScopeIsPrivateAndSitsInsideItsCapabilityFolderAndTheCorpus() throws IOException {
    Scopes scopes =
        new Scopes(
            new ProfileLoader()
                .load(
                    Files.writeString(
                        root.resolve("profile.yml"),
                        """
                        {profile: acme, version: 1, schema: hodos-profile/1,
                        files: [{id: delta, glob: '*/deltas/*.md'}, {id: part,
                        glob: '*/*.md'}], scopes: {corpus: {}, folder: {parent: corpus,
                        from: directory}, delta: {parent: folder, from: file(delta),
                        export: false}}, namespaces: {section: {declared-in: folder,
                        reach: folder}, local: {declared-in: delta, reach: folder}},
                        nodes: [{kind: section, in: part, select: heading, levels: [2],
                        pattern: '^(?P<id>\\d+)\\.\\s+(?P<title>.+)$', namespace: section},
                        {kind: test, in: delta, select: table-row, id: {column: 1},
                        namespace: local}]}
                        """)));

    assertThat(scopes.chain("billing/deltas/refund.md", "delta", Map.of("billing", "Bill")))
        .containsExactly(
            new Scope("billing/deltas/refund.md", Optional.of("billing"), false, "refund.md"),
            new Scope("billing", Optional.of(""), true, "Bill"),
            new Scope("", Optional.empty(), true, ""));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          billing/02-orders.md | billing | billing
          02-orders.md         | .       | .
          """)
  void partFileScopeIsItsFolderInsideTheCorpus(String file, String folder, String alias)
      throws IOException {
    Scopes scopes =
        new Scopes(
            new ProfileLoader()
                .load(
                    Files.writeString(
                        root.resolve("profile.yml"),
                        """
                        {profile: acme, version: 1, schema: hodos-profile/1,
                        files: [{id: delta, glob: '*/deltas/*.md'}, {id: part,
                        glob: '*/*.md'}], scopes: {corpus: {}, folder: {parent: corpus,
                        from: directory}, delta: {parent: folder, from: file(delta),
                        export: false}}, namespaces: {section: {declared-in: folder,
                        reach: folder}, local: {declared-in: delta, reach: folder}},
                        nodes: [{kind: section, in: part, select: heading, levels: [2],
                        pattern: '^(?P<id>\\d+)\\.\\s+(?P<title>.+)$', namespace: section},
                        {kind: test, in: delta, select: table-row, id: {column: 1},
                        namespace: local}]}
                        """)));

    assertThat(scopes.chain(file, "part", Map.of()))
        .containsExactly(
            new Scope(folder, Optional.of(""), true, alias),
            new Scope("", Optional.empty(), true, ""));
  }

  @Test
  void idOfDeltaFileIsDeclaredInItAndReachesItsCapabilityFolder() throws IOException {
    NodeRules rules =
        new NodeRules(
            new ProfileLoader()
                .load(
                    Files.writeString(
                        root.resolve("profile.yml"),
                        """
                        {profile: acme, version: 1, schema: hodos-profile/1,
                        files: [{id: delta, glob: '*/deltas/*.md'}, {id: part,
                        glob: '*/*.md'}], scopes: {corpus: {}, folder: {parent: corpus,
                        from: directory}, delta: {parent: folder, from: file(delta),
                        export: false}}, namespaces: {section: {declared-in: folder,
                        reach: folder}, local: {declared-in: delta, reach: folder}},
                        nodes: [{kind: section, in: part, select: heading, levels: [2],
                        pattern: '^(?P<id>\\d+)\\.\\s+(?P<title>.+)$', namespace: section},
                        {kind: test, in: delta, select: table-row, id: {column: 1},
                        namespace: local}]}
                        """)));

    assertThat(
            rules.declarations(
                new DocumentTreeBuilder()
                    .read("billing/deltas/refund.md", "| Id |\n|----|\n| T3 |\n"),
                new FileRole("delta", Map.of())))
        .extracting(declaration -> declaration.node().id(), Declaration::reach)
        .containsExactly(
            tuple(CanonicalId.namespaced("billing/deltas/refund.md", "local", "T3"), "billing"));
  }
}
