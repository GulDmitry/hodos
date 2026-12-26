package dev.hodos.adapter.profile.mention;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.markdown.DocumentTreeBuilder;
import dev.hodos.adapter.profile.load.ProfileLoader;
import dev.hodos.adapter.profile.node.NodeRules;
import dev.hodos.adapter.profile.role.FileRole;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Reference;
import dev.hodos.core.graph.Span;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.tree.DocumentTree;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MentionScanTest {

  @TempDir private Path root;

  @Test
  void bareIdAndRangeGiveFourMentionsEachWithItsSpan() throws IOException {
    Path profile =
        Files.writeString(
            root.resolve("profile.yml"),
            """
            {profile: acme, version: 1, schema: hodos-profile/1,
            files: [{id: part, glob: '*/*.md'}], scopes: {corpus: {},
            folder: {parent: corpus, from: directory}},
            namespaces: {requirement: {declared-in: folder, reach: corpus},
            section: {declared-in: corpus, reach: corpus}},
            nodes: [{kind: section, in: part, select: heading,
            namespace: section}, {kind: requirement, in: part, select: table-row,
            id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement}],
            mentions: [{pattern: '(?P<id>R\\d+)(?:[–-]R?(?P<to>\\d+))?',
            namespace: requirement, edge: mentions, range: expand},
            {pattern: '(?P<id>UC\\d+)', namespace: requirement, edge: mentions}]}
            """);

    assertThat(
            new MentionScan(new ProfileLoader().load(profile))
                .references(
                    new DocumentTreeBuilder()
                        .read(
                            "billing/07-notes.md",
                            """
                            # Notes

                            A refund follows R3,
                            and R5–R7 say when.
                            """),
                    List.of(),
                    new MentionPlace("billing", Map.of())))
        .extracting(Reference::name, Reference::span, Reference::text)
        .containsExactly(
            tuple("R3", new Span("billing/07-notes.md", 3, 3), "R3"),
            tuple("R5", new Span("billing/07-notes.md", 4, 4), "R5–R7"),
            tuple("R6", new Span("billing/07-notes.md", 4, 4), "R5–R7"),
            tuple("R7", new Span("billing/07-notes.md", 4, 4), "R5–R7"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "# Notes\n\n```\nR3\n```\n",
        "# Notes\n\nA refund follows `R3`.\n",
        "# Notes\n\nA refund follows PR3 and R3x.\n",
        "---\nid: R3\n---\n# Notes\n"
      })
  void idInFencedBlockOrBackticksOrInsideLongerWordGivesNoMention(String text) throws IOException {
    Path profile =
        Files.writeString(
            root.resolve("profile.yml"),
            """
            {profile: acme, version: 1, schema: hodos-profile/1,
            files: [{id: part, glob: '*/*.md'}], scopes: {corpus: {},
            folder: {parent: corpus, from: directory}},
            namespaces: {requirement: {declared-in: folder, reach: corpus},
            section: {declared-in: corpus, reach: corpus}},
            nodes: [{kind: section, in: part, select: heading,
            namespace: section}, {kind: requirement, in: part, select: table-row,
            id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement}],
            mentions: [{pattern: '(?P<id>R\\d+)(?:[–-]R?(?P<to>\\d+))?',
            namespace: requirement, edge: mentions, range: expand},
            {pattern: '(?P<id>UC\\d+)', namespace: requirement, edge: mentions}]}
            """);

    assertThat(
            new MentionScan(new ProfileLoader().load(profile))
                .references(
                    new DocumentTreeBuilder().read("billing/07-notes.md", text),
                    List.of(),
                    new MentionPlace("billing", Map.of())))
        .isEmpty();
  }

  @Test
  void secondPatternOfOneNamespaceGivesItsOwnMention() throws IOException {
    Path profile =
        Files.writeString(
            root.resolve("profile.yml"),
            """
            {profile: acme, version: 1, schema: hodos-profile/1,
            files: [{id: part, glob: '*/*.md'}], scopes: {corpus: {},
            folder: {parent: corpus, from: directory}},
            namespaces: {requirement: {declared-in: folder, reach: corpus},
            section: {declared-in: corpus, reach: corpus}},
            nodes: [{kind: section, in: part, select: heading,
            namespace: section}, {kind: requirement, in: part, select: table-row,
            id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement}],
            mentions: [{pattern: '(?P<id>R\\d+)(?:[–-]R?(?P<to>\\d+))?',
            namespace: requirement, edge: mentions, range: expand},
            {pattern: '(?P<id>UC\\d+)', namespace: requirement, edge: mentions}]}
            """);

    assertThat(
            new MentionScan(new ProfileLoader().load(profile))
                .references(
                    new DocumentTreeBuilder().read("billing/07-notes.md", "UC4 needs R3.\n"),
                    List.of(),
                    new MentionPlace("billing", Map.of())))
        .extracting(Reference::name)
        .containsExactly("UC4", "R3");
  }

  @Test
  void mentionComesFromTheInnermostNodeHoldingItsLineAndItsOwnIdIsNoMention() throws IOException {
    Profile profile =
        new ProfileLoader()
            .load(
                Files.writeString(
                    root.resolve("profile.yml"),
                    """
                    {profile: acme, version: 1, schema: hodos-profile/1,
                    files: [{id: part, glob: '*/*.md'}], scopes: {corpus: {},
                    folder: {parent: corpus, from: directory}},
                    namespaces: {requirement: {declared-in: folder, reach: corpus},
                    section: {declared-in: corpus, reach: corpus}},
                    nodes: [{kind: section, in: part, select: heading,
                    namespace: section}, {kind: requirement, in: part, select: table-row,
                    id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement}],
                    mentions: [{pattern: '(?P<id>R\\d+)(?:[–-]R?(?P<to>\\d+))?',
                    namespace: requirement, edge: mentions, range: expand},
                    {pattern: '(?P<id>UC\\d+)', namespace: requirement, edge: mentions}]}
                    """));
    DocumentTree tree =
        new DocumentTreeBuilder()
            .read(
                "billing/03-rules.md",
                """
                # Rules

                | Id | Rule |
                |----|------|
                | R11 | A refund is paid |
                | R13 | R13 follows R3 |
                | R12 | A refund is late |
                """);

    assertThat(
            new MentionScan(profile)
                .references(
                    tree,
                    new NodeRules(profile)
                        .ruled(tree, new FileRole("part", new TreeMap<>()))
                        .nodes(),
                    new MentionPlace("billing", Map.of())))
        .extracting(Reference::from, Reference::name)
        .containsExactly(tuple(CanonicalId.namespaced("billing", "requirement", "R13"), "R3"));
  }

  @Test
  void qualifiedMentionKeepsItsQualifierAndPrefixMentionTakesTheNamespaceOfItsPrefix()
      throws IOException {
    Path profile =
        Files.writeString(
            root.resolve("profile.yml"),
            """
            {profile: acme, version: 1, schema: hodos-profile/1,
            files: [{id: part, glob: '*/*.md'}],
            scopes: {corpus: {}, folder: {parent: corpus, from: directory}},
            namespaces: {section: {declared-in: folder, reach: folder},
            decision: {declared-in: folder, reach: corpus}},
            nodes: [{kind: section, in: part, select: heading, namespace: section},
            {kind: decision, in: part, select: table-row, id: {column: 1}, namespace: decision}],
            mentions: [{pattern: '(?:(?P<qualifier>[A-Z][a-z]+)\\s+)?§(?P<id>\\d+)',
            namespace: section, edge: mentions},
            {pattern: '\\b(?P<prefix>D)(?P<n>\\d+)\\b', namespace: by-prefix, edge: mentions}]}
            """);

    assertThat(
            new MentionScan(new ProfileLoader().load(profile))
                .references(
                    new DocumentTreeBuilder()
                        .read("billing/07-notes.md", "Shipping §7 needs D4.\n"),
                    List.of(),
                    new MentionPlace("billing", Map.of("D", "decision"))))
        .extracting(Reference::qualifier, Reference::name, Reference::namespace)
        .containsExactly(
            tuple(Optional.of("Shipping"), "7", "section"),
            tuple(Optional.empty(), "D4", "decision"));
  }

  @Test
  void mentionWrittenWithDateCarriesThatDateAndOneWrittenWithoutCarriesNone() throws IOException {
    Path profile =
        Files.writeString(
            root.resolve("profile.yml"),
            """
            {profile: acme, version: 1, schema: hodos-profile/1,
            files: [{id: part, glob: '*.md'}], scopes: {corpus: {}},
            namespaces: {decision: {declared-in: corpus, reach: corpus}},
            nodes: [{kind: decision, in: part, select: heading,
            pattern: '^(?P<id>D\\d+)$', namespace: decision}],
            mentions: [{pattern: '(?P<date>\\d{4}-\\d{2}-\\d{2}) \\((?P<id>D\\d+)\\)',
            namespace: decision, edge: mentions},
            {pattern: '(?P<id>D\\d+)', namespace: decision, edge: mentions}]}
            """);
    MentionScan scan = new MentionScan(new ProfileLoader().load(profile));
    CanonicalId from = new CanonicalId("answer.md");
    CanonicalId to = new CanonicalId("#decision:D3");
    Span span = new Span("answer.md", 1, 1);

    assertThat(
            scan.dated(new Edge(from, EdgeKind.MENTIONS, to, span, "D3", "2026-11-02 (D3)"))
                .attributes())
        .containsExactly(entry(Edge.DATED, "2026-11-02"));
    assertThat(scan.dated(new Edge(from, EdgeKind.MENTIONS, to, span, "D3", "D3")).attributes())
        .isEmpty();
  }
}
