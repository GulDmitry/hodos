package dev.hodos.adapter.profile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.fuzz.TestMutatedTextBuilder;
import dev.hodos.adapter.profile.manifest.ManifestFacts;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.MemoryDeclarations;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ProfileReaderTest {

  @Test
  void whenEveryPageIsReadAloneThenTheirNodesTogetherAreThoseOfTheWholeRead() {
    ProfileReader reader =
        new Profiles()
            .loaded(
                "acme/profile.yml",
                """
                {profile: acme, version: 1, schema: hodos-profile/1,
                files: [{id: manifest, glob: '*/manifest.yml'}, {id: part, glob: '*/*.md'}],
                scopes: {corpus: {}, folder: {parent: corpus, from: directory,
                alias-from: {file: manifest, path: /alias}}},
                namespaces: {requirement: {declared-in: folder, reach: corpus,
                prefixes-from: {file: manifest, path: /prefixes}}},
                nodes: [{kind: requirement, in: part, select: table-row,
                id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement}],
                mentions: [{pattern: '(?:(?P<qualifier>[A-Z][a-z]+) )?(?P<id>R\\d+)',
                namespace: requirement, edge: mentions}]}
                """);
    SortedMap<String, String> files =
        new TreeMap<>(
            Map.of(
                "billing/manifest.yml",
                "alias: Ledger\nprefixes: [{prefix: R, from: 1, to: 9, file: rules.md}]",
                "billing/rules.md",
                "| Id | Rule |\n|----|------|\n| R1 | paid once |\n| R2 | late |\n",
                "shipping/notes.md",
                "# Notes\n\nLedger R1 holds, R7 does not.\n"));
    ManifestFacts manifests =
        reader.manifests(
            new TreeMap<>(Map.of("billing/manifest.yml", files.get("billing/manifest.yml"))));
    MemoryDeclarations lookup =
        MemoryDeclarations.of(
            files.entrySet().stream()
                .map(file -> reader.declarations(file.getKey(), file.getValue(), manifests))
                .toList());

    List<Reading> alone =
        files.entrySet().stream()
            .map(file -> reader.page(file.getKey(), file.getValue(), manifests, lookup))
            .toList();

    Reading whole = reader.read(files);
    assertThat(alone.stream().flatMap(page -> page.pages().nodes().stream()))
        .containsExactlyInAnyOrderElementsOf(whole.pages().nodes());
    assertThat(alone.stream().flatMap(page -> page.facts().nodes().stream()))
        .containsExactlyInAnyOrderElementsOf(whole.facts().nodes());
    assertThat(alone.stream().flatMap(page -> page.facts().edges().stream()))
        .containsExactlyInAnyOrderElementsOf(whole.facts().edges());
    assertThat(alone.stream().flatMap(page -> page.facts().diagnostics().stream()))
        .containsExactlyInAnyOrderElementsOf(whole.facts().diagnostics());
  }

  @Test
  void manifestAliasQualifiesMentionAcrossFoldersAndIdOutsideItsOwnerFileIsRangeOwner() {
    Reading reading =
        new Profiles()
            .loaded(
                "acme/profile.yml",
                """
                {profile: acme, version: 1, schema: hodos-profile/1,
                files: [{id: manifest, glob: '*/manifest.yml'}, {id: part, glob: '*/*.md'}],
                ignore: [{heading: '^Notes$'}],
                scopes: {corpus: {}, folder: {parent: corpus, from: directory,
                alias-from: {file: manifest, path: /alias}}},
                namespaces: {requirement: {declared-in: folder, reach: corpus,
                prefixes-from: {file: manifest, path: /prefixes}}},
                nodes: [{kind: requirement, in: part, select: table-row,
                id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement}],
                mentions: [{pattern: '(?:(?P<qualifier>[A-Z][a-z]+) )?(?P<id>R\\d+)',
                namespace: requirement, edge: mentions}]}
                """)
            .read(
                new TreeMap<>(
                    Map.of(
                        "billing/manifest.yml",
                        "alias: Ledger\nprefixes: [{prefix: R, from: 1, to: 9, file: rules.md}]",
                        "billing/rules.md",
                        "| Id | Rule |\n|----|------|\n| R1 | paid once |\n| R2 | late |\n",
                        "billing/late.md",
                        "| Id | Rule |\n|----|------|\n| R3 | reminded |\n",
                        "shipping/notes.md",
                        "# Notes\n\nLedger R1 holds.\n")));

    assertThat(reading.facts().nodes())
        .extracting(Node::id)
        .containsExactly(
            CanonicalId.namespaced("billing", "requirement", "R3"),
            CanonicalId.namespaced("billing", "requirement", "R1"),
            CanonicalId.namespaced("billing", "requirement", "R2"));
    assertThat(reading.facts().edges())
        .extracting(Edge::from, Edge::to, Edge::resolved)
        .containsExactly(
            tuple(
                new CanonicalId("shipping/notes.md"),
                CanonicalId.namespaced("billing", "requirement", "R1"),
                true));
    assertThat(reading.facts().diagnostics())
        .containsExactly(
            new Diagnostic(
                "range-owner",
                "R3 is owned by billing/rules.md",
                List.of(new Span("billing/late.md", 3, 3))));
    assertThat(reading.pages().nodes())
        .extracting(Node::id)
        .contains(new CanonicalId("shipping/notes.md"), new CanonicalId("shipping/notes.md#notes"))
        .doesNotContain(new CanonicalId("billing/manifest.yml"));
  }

  @Test
  void referencesEveryMentionRuleAllowsAreTheReadersAllowList() {
    ProfileReader reader =
        new Profiles()
            .loaded(
                "acme/profile.yml",
                "{profile: acme, version: 1, schema: hodos-profile/1,"
                    + " scopes: {corpus: {}, folder: {parent: corpus, from: directory}},"
                    + " namespaces: {requirement: {declared-in: folder, reach: corpus},"
                    + " decision: {declared-in: folder, reach: corpus}},"
                    + " mentions: [{pattern: '\\b(?P<id>R\\d+)\\b', namespace: requirement,"
                    + " edge: mentions, allow: [R99, R98]},"
                    + " {pattern: '\\b(?P<id>D\\d+)\\b', namespace: decision, edge: mentions,"
                    + " allow: [D0]}]}");

    assertThat(reader.allowed()).containsExactlyInAnyOrder("R99", "R98", "D0");
  }

  @Test
  void hookReplacesTheNodesItsFilesRulesBuiltAndAddsItsKinds() {
    ProfileReader reader =
        new Profiles()
            .loaded(
                "acme/profile.yml",
                "{profile: acme, version: 1, schema: hodos-profile/1, hooks: [fake-drop],"
                    + " files: [{id: part, glob: '*.md'}],"
                    + " nodes: [{kind: rule, in: part, select: heading}]}");

    Reading reading = reader.read(new TreeMap<>(Map.of("login.md", "# Login\n")));

    assertThat(reading.facts().nodes()).isEmpty();
    assertThat(reading.fired()).containsExactly("/nodes/0");
    assertThat(reader.kinds())
        .containsExactlyInAnyOrder(
            NodeKind.DOCUMENT, NodeKind.SECTION, NodeKind.RULE, NodeKind.TERM);
  }

  @Test
  void fieldEdgeFiresOnlyTheFieldOfTheRuleThatBuiltItsNode() {
    Reading reading =
        new Profiles()
            .loaded(
                "acme/profile.yml",
                """
                {profile: acme, version: 1, schema: hodos-profile/1,
                files: [{id: part, glob: '*/*.md'}],
                scopes: {corpus: {}, folder: {parent: corpus, from: directory}},
                namespaces: {decision: {declared-in: folder, reach: corpus}},
                nodes: [{kind: decision, in: part, select: field-table, under-heading: Accepted,
                id: {heading-pattern: '^(?P<id>D\\d+)\\b'}, namespace: decision,
                fields: {Supersedes: {edge: supersedes}}},
                {kind: decision, in: part, select: field-table, under-heading: Rejected,
                id: {heading-pattern: '^(?P<id>D\\d+)\\b'}, namespace: decision,
                fields: {Supersedes: {edge: supersedes}}}],
                mentions: [{pattern: '(?P<id>D\\d+)', namespace: decision, edge: mentions}]}
                """)
            .read(
                new TreeMap<>(
                    Map.of(
                        "billing/decisions.md",
                        """
                        # Accepted

                        ## D3 Refunds are paid twice

                        | Field | Value |
                        |-------|-------|
                        | Status | open |

                        # Rejected

                        ## D7 Refunds are paid once

                        | Field | Value |
                        |-------|-------|
                        | Supersedes | D3 |
                        """)));

    assertThat(reading.fired())
        .containsExactly("/mentions/0", "/nodes/0", "/nodes/1", "/nodes/1/fields/Supersedes");
  }

  @Test
  void idOnRowFieldTableReadsGivesOnlyTheFieldEdgeAndFiresItsFieldAndMention() {
    ProfileReader reader =
        new Profiles()
            .loaded(
                "acme/profile.yml",
                """
                {profile: acme, version: 1, schema: hodos-profile/1,
                files: [{id: part, glob: '*/*.md'}, {id: other, glob: 'other/*.md'}],
                scopes: {corpus: {}, folder: {parent: corpus, from: directory}},
                namespaces: {decision: {declared-in: folder, reach: corpus}},
                nodes: [{kind: decision, in: part, select: field-table,
                id: {heading-pattern: '^(?P<id>D\\d+)\\b'}, namespace: decision,
                fields: {Supersedes: {edge: supersedes}, Amends: {edge: depends-on},
                Status: {targets: decision}}}, {kind: decision, in: other, select: field-table,
                fields: {Supersedes: {edge: supersedes}}}],
                mentions: [{pattern: '(?P<id>D\\d+)', namespace: decision, edge: mentions},
                {pattern: '(?P<id>T\\d+)', namespace: decision, edge: mentions}]}
                """);

    Reading reading =
        reader.read(
            new TreeMap<>(
                Map.of(
                    "billing/decisions.md",
                    """
                    ## D3 Refunds are paid twice

                    | Field | Value |
                    |-------|-------|
                    | Status | open |

                    ## D7 Refunds are paid once

                    | Field | Value |
                    |-------|-------|
                    | Supersedes | D3 |
                    """)));

    assertThat(reading.facts().edges())
        .extracting(Edge::kind, Edge::to)
        .containsExactly(
            tuple(EdgeKind.SUPERSEDES, CanonicalId.namespaced("billing", "decision", "D3")));
    assertThat(reader.rules())
        .containsExactly(
            "/mentions/0",
            "/mentions/1",
            "/nodes/0",
            "/nodes/0/fields/Amends",
            "/nodes/0/fields/Supersedes",
            "/nodes/1",
            "/nodes/1/fields/Supersedes");
    assertThat(reading.fired())
        .containsExactly("/mentions/0", "/nodes/0", "/nodes/0/fields/Supersedes");
  }

  @Test
  void headingTwoRulesClaimIsDeclaredThroughItsNamespacedRuleAndMentionBindsToIt() {
    Reading reading =
        new Profiles()
            .loaded(
                "acme/profile.yml",
                """
                {profile: acme, version: 1, schema: hodos-profile/1,
                files: [{id: part, glob: '*/*.md'}],
                scopes: {corpus: {}, folder: {parent: corpus, from: directory}},
                namespaces: {requirement: {declared-in: folder, reach: corpus}},
                nodes: [{kind: section, in: part, select: heading, levels: [2]},
                {kind: requirement, in: part, select: heading, levels: [1]},
                {kind: requirement, in: part, select: heading, levels: [2],
                namespace: requirement}],
                mentions: [{pattern: '(?P<id>login)', namespace: requirement, edge: mentions}]}
                """)
            .read(
                new TreeMap<>(
                    Map.of(
                        "billing/login.md",
                        "# Overview\n\n## Login\n",
                        "billing/notes.md",
                        "See login.\n")));

    assertThat(reading.facts().edges())
        .extracting(Edge::to, Edge::resolved)
        .containsExactly(tuple(CanonicalId.namespaced("billing", "requirement", "login"), true));
  }

  @Test
  void tableWhoseHeaderNoRuleClaimsGivesOneUnmatchedStructureNamingFileAndLine() {
    Reading reading =
        new Profiles()
            .loaded(
                "acme/profile.yml",
                """
                {profile: acme, version: 1, schema: hodos-profile/1,
                files: [{id: part, glob: '*/*.md'}, {id: other, glob: 'other/*.md'}],
                ignore: [{table: '^Owner \\| Team$', in: other}, {table: '^Id \\| Owner$'}],
                nodes: [{kind: section, in: part, select: heading},
                {kind: requirement, in: part, select: table-row,
                id: {column: 1, pattern: '^R\\d+$'}}]}
                """)
            .read(
                new TreeMap<>(
                    Map.of(
                        "billing/rules.md",
                        """
                        # Rules

                        | Id | Rule |
                        |----|------|
                        | R1 | paid once |

                        ## Owners

                        | Owner | Team |
                        |-------|------|
                        | me | ledger |
                        """)));

    assertThat(reading.facts().diagnostics())
        .containsExactly(
            new Diagnostic(
                "unmatched-structure",
                "Owner | Team",
                List.of(new Span("billing/rules.md", 9, 9))));
  }

  @Provide
  Arbitrary<String> pages() {
    return new TestMutatedTextBuilder(TestMutatedTextBuilder.PAGE).build();
  }

  @Property(seed = "97")
  boolean whenPageIsAnyTextThenTheReaderGivesGraphOrRefusalNeverAnotherException(
      @ForAll("pages") String page) {
    try {
      new Profiles()
          .loaded(
              "fuzz/profile.yml",
              """
              {profile: fuzz, version: 1, schema: hodos-profile/1,
              files: [{id: part, glob: '*.md'}],
              scopes: {corpus: {}},
              namespaces: {requirement: {declared-in: corpus, reach: corpus}},
              nodes: [{kind: requirement, in: part, select: table-row,
              id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement}],
              mentions: [{pattern: '(?P<id>R\\d+)', namespace: requirement, edge: mentions}]}
              """)
          .read(new TreeMap<>(Map.of("a.md", page)));
      return true;
    } catch (ConfigurationException _) {
      return true;
    }
  }

  @Nested
  class Unmatched {

    @Test
    void tableAnIgnoreRuleNamesGivesNothing() {
      Reading reading =
          new Profiles()
              .loaded(
                  "acme/profile.yml",
                  """
                  {profile: acme, version: 1, schema: hodos-profile/1,
                  files: [{id: part, glob: '*/*.md'}],
                  ignore: [{table: '^Owner \\| Team$', in: part}, {heading: '^Owners$'}],
                  nodes: [{kind: section, in: part, select: heading, levels: [1]},
                  {kind: requirement, in: part, select: table-row,
                  id: {column: 1, pattern: '^R\\d+$'}}]}
                  """)
              .read(
                  new TreeMap<>(
                      Map.of(
                          "billing/rules.md",
                          """
                          # Rules

                          | Id | Rule |
                          |----|------|
                          | R1 | paid once |

                          ## Owners

                          | Owner | Team |
                          |-------|------|
                          | me | ledger |
                          """)));

      assertThat(reading.facts().diagnostics()).isEmpty();
    }

    @Test
    void headingNoRuleClaimsGivesOneUnmatchedStructureNamingItsText() {
      Reading reading =
          new Profiles()
              .loaded(
                  "acme/profile.yml",
                  """
                  {profile: acme, version: 1, schema: hodos-profile/1,
                  files: [{id: part, glob: '*/*.md'}],
                  ignore: [{table: '^Owner'}],
                  nodes: [{kind: section, in: part, select: heading, levels: [1]},
                  {kind: requirement, in: part, select: table-row,
                  id: {column: 1, pattern: '^R\\d+$'}}]}
                  """)
              .read(
                  new TreeMap<>(
                      Map.of(
                          "billing/rules.md",
                          """
                          # Rules

                          | Id | Rule |
                          |----|------|
                          | R1 | paid once |

                          ## Owners

                          | Owner | Team |
                          |-------|------|
                          | me | ledger |
                          """)));

      assertThat(reading.facts().diagnostics())
          .containsExactly(
              new Diagnostic(
                  "unmatched-structure", "Owners", List.of(new Span("billing/rules.md", 7, 7))));
    }

    @Test
    void headingAndTableInsideListItemNoRuleClaimsGiveOneUnmatchedStructureEach() {
      Reading reading =
          new Profiles()
              .loaded(
                  "acme/profile.yml",
                  """
                  {profile: acme, version: 1, schema: hodos-profile/1,
                  files: [{id: part, glob: '*/*.md'}],
                  nodes: [{kind: section, in: part, select: heading, levels: [1]}]}
                  """)
              .read(
                  new TreeMap<>(
                      Map.of(
                          "billing/rules.md",
                          """
                          # Rules

                          - ## Owners

                            | Owner | Team |
                            |-------|------|
                            | me | ledger |
                          """)));

      assertThat(reading.facts().diagnostics())
          .containsExactly(
              new Diagnostic(
                  "unmatched-structure", "Owners", List.of(new Span("billing/rules.md", 3, 3))),
              new Diagnostic(
                  "unmatched-structure",
                  "Owner | Team",
                  List.of(new Span("billing/rules.md", 5, 5))));
    }
  }
}
