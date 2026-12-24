package dev.hodos.adapter.profile.load;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.profile.Column;
import dev.hodos.core.profile.FieldRule;
import dev.hodos.core.profile.FileSelector;
import dev.hodos.core.profile.IdRule;
import dev.hodos.core.profile.IgnoreRule;
import dev.hodos.core.profile.MentionRule;
import dev.hodos.core.profile.Namespace;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.profile.ProfileException;
import dev.hodos.core.profile.ScopeRule;
import dev.hodos.core.profile.Selection;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ProfileLoaderTest {

  @TempDir private Path root;

  @ParameterizedTest
  @CsvSource({"(?P<id>R\\d+)", "(?<id>R\\d+)"})
  void aPatternNamingItsGroupInEitherSyntaxLoads(String pattern) throws IOException {
    Path file = root.resolve("profile.yml");
    Files.writeString(
        file,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " scopes: {corpus: {}, folder: {parent: corpus, from: directory}},"
            + " namespaces: {requirement: {declared-in: folder, reach: corpus}},"
            + " mentions: [{pattern: '"
            + pattern
            + "', namespace: requirement, edge: mentions}]}");

    assertThat(new ProfileLoader().load(file).mentions())
        .containsExactly(
            new MentionRule(pattern, "requirement", EdgeKind.MENTIONS, false, List.of()));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '"',
      textBlock =
          """
          (?P<id>R\\d+)-\\1 | invalid escape sequence
          (?P<id>R(?=\\d)) | invalid or unsupported Perl syntax
          """)
  void aPatternRe2jRefusesFailsNamingThePatternAndWhatRe2jRefused(String pattern, String refusal)
      throws IOException {
    Path file = root.resolve("profile.yml");
    Files.writeString(
        file,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " scopes: {corpus: {}, folder: {parent: corpus, from: directory}},"
            + " namespaces: {requirement: {declared-in: folder, reach: corpus}},"
            + " mentions: [{pattern: '"
            + pattern
            + "', namespace: requirement, edge: mentions}]}");

    assertThatThrownBy(() -> new ProfileLoader().load(file))
        .isInstanceOf(ProfileException.class)
        .hasMessageContaining(file.toString())
        .hasMessageContaining("`" + pattern + "`")
        .hasMessageContaining("/mentions/0/pattern")
        .hasMessageContaining(refusal);
  }

  @Test
  void aProfileOfTheSchemaLoadsIntoItsRecord() throws IOException {
    Path file = root.resolve("profile.yml");
    Files.writeString(
        file,
        """
        profile: acme
        version: 3
        schema: hodos-profile/1
        files:
          - { id: part, glob: "*/*.md", header: '^<!--\\s*(?P<role>part)\\s*-->' }
        ignore:
          - { glob: "**/archive/**" }
        scopes:
          corpus: {}
          folder: { parent: corpus, from: directory }
        namespaces:
          decision: { declared-in: folder, reach: corpus }
        nodes:
          - kind: decision
            in: part
            select: field-table
            under-heading: Decisions
            id: { heading-pattern: '^(?P<id>D\\d+)\\b' }
            namespace: decision
            fields:
              Supersedes: { edge: supersedes, targets: decision }
              Owner: { column: 2 }
        mentions:
          - { pattern: '\\b(?P<id>D\\d+)\\b', namespace: decision, edge: mentions, allow: [D0] }
        defaults:
          roots: [README.md, "*/index.md"]
          exempt:
            - { path: "**/archive/**", gates: [size], reason: an archive is never edited }
        """);

    assertThat(new ProfileLoader().load(file))
        .isEqualTo(
            new Profile(
                "acme",
                List.of(
                    new FileSelector(
                        "part", "*/*.md", Optional.of("^<!--\\s*(?P<role>part)\\s*-->"))),
                List.of(
                    new IgnoreRule(
                        Optional.of("**/archive/**"),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty(),
                        List.of(),
                        Optional.empty())),
                List.of(
                    new ScopeRule(
                        "corpus",
                        Optional.empty(),
                        Optional.empty(),
                        true,
                        Optional.empty(),
                        List.of()),
                    new ScopeRule(
                        "folder",
                        Optional.of("corpus"),
                        Optional.of("directory"),
                        true,
                        Optional.empty(),
                        List.of())),
                List.of(new Namespace("decision", "folder", "corpus", Optional.empty())),
                List.of(
                    new NodeRule(
                        NodeKind.DECISION,
                        "part",
                        new Selection("field-table", List.of(), Optional.of("Decisions")),
                        Optional.empty(),
                        new IdRule(List.of(), Optional.empty(), Optional.of("^(?P<id>D\\d+)\\b")),
                        Optional.of("decision"),
                        List.of(
                            new FieldRule(
                                "Supersedes",
                                List.of(),
                                Optional.of(EdgeKind.SUPERSEDES),
                                List.of(NodeKind.DECISION),
                                new TreeMap<>()),
                            new FieldRule(
                                "Owner",
                                List.of(new Column.Position(2)),
                                Optional.empty(),
                                List.of(),
                                new TreeMap<>())))),
                List.of(
                    new MentionRule(
                        "\\b(?P<id>D\\d+)\\b",
                        "decision",
                        EdgeKind.MENTIONS,
                        false,
                        List.of("D0"))),
                List.of()));
    assertThat(new ProfileLoader().defaults(file.toString(), Files.readString(file)))
        .hasToString(
            "ProfileDefaults[roots=[README.md, */index.md], exempt=[Exemption[path=**/archive/**,"
                + " gates=[size], reason=an archive is never edited]]]");
  }

  @Test
  void aKeyOutsideTheSchemaFailsNamingTheKeyAndTheRule() throws IOException {
    Path file = root.resolve("profile.yml");
    Files.writeString(
        file,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " nodes: [{kind: section, in: part, select: heading, when: draft}]}");

    assertThatThrownBy(() -> new ProfileLoader().load(file))
        .isInstanceOf(ProfileException.class)
        .hasMessageContaining(file.toString())
        .hasMessageContaining("/nodes/0")
        .hasMessageContaining("when");
  }

  @Test
  void aKeyTheSelectDoesNotReadFailsLoadingNamingTheKeyAndTheSelect() throws IOException {
    Path file = root.resolve("profile.yml");
    Files.writeString(
        file,
        "{profile: acme, version: 1, schema: hodos-profile/1, files: [{id: part, glob: '*.md'}],"
            + " nodes: [{kind: requirement, in: part, select: table-row, pattern: '^R'}]}");

    assertThatThrownBy(() -> new ProfileLoader().load(file))
        .isInstanceOf(ProfileException.class)
        .hasMessageContaining(file.toString())
        .hasMessageContaining("/nodes/0/pattern")
        .hasMessageContaining("`table-row`");
  }

  @Test
  void aKeyWrittenTwiceFailsNamingTheKey() throws IOException {
    Path file = root.resolve("profile.yml");
    Files.writeString(file, "profile: acme\nversion: 1\nschema: hodos-profile/1\nprofile: other\n");

    assertThatThrownBy(() -> new ProfileLoader().load(file))
        .isInstanceOf(ProfileException.class)
        .hasMessageStartingWith(file + ": ")
        .hasMessageContaining("profile");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '"',
      textBlock =
          """
          {profile: acme, version: 1, schema: hodos-profile/1, nodes: [{kind: story, in: part, select: heading}]} | story | /nodes/0/kind
          {profile: acme, version: 1, schema: hodos-profile/1, namespaces: {section: {declared-in: folder, reach: folder}}, mentions: [{pattern: '(?P<id>\\d+)', namespace: section, edge: cites}]} | cites | /mentions/0/edge
          {profile: acme, version: 1, schema: hodos-profile/1, nodes: [{kind: decision, in: part, select: field-table, fields: {Supersedes: {edge: replaces}}}]} | replaces | /nodes/0/fields/Supersedes/edge
          {profile: acme, version: 1, schema: hodos-profile/1, nodes: [{kind: decision, in: part, select: field-table, fields: {Supersedes: {edge: supersedes, targets: [decision, story]}}}]} | story | /nodes/0/fields/Supersedes/targets/1
          {profile: acme, version: 1, schema: hodos-profile/1, nodes: [{kind: decision, in: part, select: field-table, fields: {Supersedes: {edge: supersedes, targets: story}}}]} | story | /nodes/0/fields/Supersedes/targets
          """)
  void aRuleNamingKindTheGraphDoesNotHaveFailsNamingTheKind(
      String profile, String kind, String place) throws IOException {
    Path file = root.resolve("profile.yml");
    Files.writeString(file, profile);

    assertThatThrownBy(() -> new ProfileLoader().load(file))
        .isInstanceOf(ProfileException.class)
        .hasMessageContaining(file.toString())
        .hasMessageContaining("`" + kind + "`")
        .hasMessageContaining(place);
  }

  @Test
  void aNamedGroupNoRuleReadsFailsNamingTheGroup() throws IOException {
    Path file = root.resolve("profile.yml");
    Files.writeString(
        file,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " scopes: {corpus: {}, folder: {parent: corpus, from: directory}},"
            + " namespaces: {requirement: {declared-in: folder, reach: corpus}},"
            + " mentions: [{pattern: '(?P<owner>[A-Z]+)-(?P<id>\\d+)', namespace: requirement,"
            + " edge: mentions}]}");

    assertThatThrownBy(() -> new ProfileLoader().load(file))
        .isInstanceOf(ProfileException.class)
        .hasMessageContaining(file.toString())
        .hasMessageContaining("`owner`")
        .hasMessageContaining("`(?P<owner>[A-Z]+)-(?P<id>\\d+)`")
        .hasMessageNotContaining("`id`");
  }

  @Test
  void theExampleProfileOfTheDesignLoads() throws URISyntaxException {
    Path file =
        Path.of(
            Objects.requireNonNull(getClass().getResource("/examples/example-custom/profile.yml"))
                .toURI());

    Profile profile = new ProfileLoader().load(file);

    assertThat(profile.files()).hasSize(4);
    assertThat(profile.namespaces())
        .extracting(Namespace::name)
        .containsExactly("section", "requirement", "local");
    assertThat(profile.nodes()).hasSize(5);
    assertThat(profile.mentions()).hasSize(2);
  }

  @Test
  void aFileThatCannotBeReadFailsNamingItsPath() {
    Path file = root.resolve("missing.yml");

    assertThatThrownBy(() -> new ProfileLoader().load(file))
        .isInstanceOf(UncheckedIOException.class)
        .hasMessageContaining(file.toString());
  }
}
