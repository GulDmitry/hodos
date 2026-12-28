package dev.hodos.adapter.profile.declare;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.markdown.DocumentTreeBuilder;
import dev.hodos.adapter.profile.load.ProfileLoader;
import dev.hodos.adapter.profile.manifest.Manifest;
import dev.hodos.adapter.profile.manifest.RangeOwners;
import dev.hodos.adapter.profile.role.FileRole;
import dev.hodos.adapter.profile.role.Roled;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Declaration;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import dev.hodos.core.profile.Profile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FileNodesTest {

  @TempDir private Path root;

  @Test
  void twoFoldersDeclaringSectionSevenGiveTwoNodesAndNoDuplicate() throws IOException {
    FileNodes files =
        new FileNodes(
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
                        """)),
            List.of());
    DocumentTreeBuilder trees = new DocumentTreeBuilder();
    FileRole part = new FileRole("part", new TreeMap<>());

    Graph graph =
        new GraphBuilder()
            .add(
                new Fragment(
                    files
                        .declare(
                            new Roled(
                                trees.read("billing/02-orders.md", "## 7. Refunds\n"), part, ""),
                            Map.of())
                        .nodes(),
                    List.of(),
                    List.of()))
            .add(
                new Fragment(
                    files
                        .declare(
                            new Roled(
                                trees.read("shipping/01-parcels.md", "## 7. Parcels\n"), part, ""),
                            Map.of())
                        .nodes(),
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
    FileNodes files =
        new FileNodes(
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
                        """)),
            List.of());

    Graph graph =
        new GraphBuilder()
            .add(
                new Fragment(
                    files
                        .declare(
                            new Roled(
                                new DocumentTreeBuilder()
                                    .read(
                                        "billing/02-orders.md",
                                        "## 7. Refunds\n\n| Id |\n|----|\n| 7 |\n"),
                                new FileRole("part", new TreeMap<>()),
                                ""),
                            Map.of())
                        .nodes(),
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
    FileNodes files =
        new FileNodes(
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
                        """)),
            List.of());
    FileRole part = new FileRole("part", new TreeMap<>());
    DocumentTreeBuilder trees = new DocumentTreeBuilder();

    Graph graph =
        new GraphBuilder()
            .add(
                new Fragment(
                    files
                        .declare(
                            new Roled(
                                trees.read("billing/04-returns.md", "## 7. Returns\n"), part, ""),
                            Map.of())
                        .nodes(),
                    List.of(),
                    List.of()))
            .add(
                new Fragment(
                    files
                        .declare(
                            new Roled(
                                trees.read("billing/02-orders.md", "## 7. Refunds\n"), part, ""),
                            Map.of())
                        .nodes(),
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
  void idOfDeltaFileIsDeclaredInItAndReachesItsCapabilityFolder() throws IOException {
    FileNodes files =
        new FileNodes(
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
                        """)),
            List.of());

    assertThat(
            files
                .declare(
                    new Roled(
                        new DocumentTreeBuilder()
                            .read("billing/deltas/refund.md", "| Id |\n|----|\n| T3 |\n"),
                        new FileRole("delta", new TreeMap<>()),
                        ""),
                    Map.of())
                .declarations())
        .extracting(declaration -> declaration.node().id(), Declaration::reach)
        .containsExactly(
            tuple(CanonicalId.namespaced("billing/deltas/refund.md", "local", "T3"), "billing"));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          billing/07-notes.md  | R12 is owned by billing/03-rules.md at billing/07-notes.md:3
          billing/03-rules.md  |
          shipping/07-notes.md |
          """)
  void idOfItsFolderDeclaredOutsideItsRangeGivesOneRangeOwnerNamingIdAndBothFiles(
      String file, @Nullable String found) throws IOException {
    Profile profile =
        new ProfileLoader()
            .load(
                Files.writeString(
                    root.resolve("profile.yml"),
                    """
                    {profile: acme, version: 1, schema: hodos-profile/1,
                    files: [{id: manifest, glob: '*/manifest.yml', format: yaml},
                    {id: owners, glob: '*/owners.yml', format: yaml}, {id: part,
                    glob: '*/*.md'}], scopes: {corpus: {}, folder: {parent: corpus,
                    from: directory, alias-from: {file: manifest, path: /alias}}},
                    namespaces: {requirement: {declared-in: folder, reach: corpus,
                    prefixes-from: {file: manifest, path: /prefixes}},
                    decision: {declared-in: folder, reach: corpus,
                    prefixes-from: {file: owners, path: /decisions}}},
                    nodes: [{kind: requirement, in: part, select: table-row,
                    id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement},
                    {kind: decision, in: part, select: field-table,
                    id: {heading-pattern: '^(?P<id>D\\d+)'}, namespace: decision}]}
                    """));

    assertThat(
            new RangeOwners()
                .diagnostics(
                    new Manifest(profile)
                        .read(
                            "billing/manifest.yml",
                            "manifest",
                            """
                            alias: Billing
                            prefixes:
                              - { prefix: R, from: 21, to: 40, file: 04-more-rules.md }
                              - { prefix: R, from: 1, to: 20, file: 03-rules.md }
                            """)
                        .prefixes(),
                    new FileNodes(profile, List.of())
                        .declare(
                            new Roled(
                                new DocumentTreeBuilder().read(file, "| Id |\n|----|\n| R12 |\n"),
                                new FileRole("part", new TreeMap<>()),
                                ""),
                            Map.of())
                        .declarations()))
        .extracting(diagnostic ->
            diagnostic.subject()
                + " at "
                + diagnostic.spans().getFirst().file()
                + ":"
                + diagnostic.spans().getFirst().firstLine())
        .containsExactlyElementsOf(Stream.ofNullable(found).toList());
  }

  @Test
  void termWithAliasesIsDeclaredUnderItsNameAndEachAlias() throws IOException {
    FileNodes files =
        new FileNodes(
            new ProfileLoader()
                .load(
                    Files.writeString(
                        root.resolve("profile.yml"),
                        """
                        {profile: acme, version: 1, schema: hodos-profile/1,
                        files: [{id: glossary, glob: glossary.md}], scopes: {corpus: {}},
                        namespaces: {term: {declared-in: corpus, reach: corpus}},
                        nodes: [{kind: term, in: glossary, select: table-row,
                        id: {column: Term}, namespace: term,
                        fields: {aliases: {column: Aliases}}}]}
                        """)),
            List.of());

    Declared declared =
        files.declare(
            new Roled(
                new DocumentTreeBuilder()
                    .read(
                        "glossary.md",
                        "| Term | Aliases |\n|------|---------|\n| ledger | book, journal |\n"),
                new FileRole("glossary", new TreeMap<>()),
                ""),
            Map.of());

    assertThat(declared.declarations())
        .extracting(declaration -> declaration.node().id(), Declaration::name)
        .containsExactly(
            tuple(CanonicalId.namespaced("", "term", "ledger"), "ledger"),
            tuple(CanonicalId.namespaced("", "term", "ledger"), "book"),
            tuple(CanonicalId.namespaced("", "term", "ledger"), "journal"));
  }
}
