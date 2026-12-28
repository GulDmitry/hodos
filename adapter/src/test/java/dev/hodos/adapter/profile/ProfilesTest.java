package dev.hodos.adapter.profile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.profile.ProfileException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProfilesTest {

  @TempDir private Path root;

  @Test
  void theBuiltInProfileOpenspecReadsCapabilitiesRequirementsScenariosChangesAndTerms() {
    assertThat(new Profiles().reader("openspec", root).kinds())
        .containsExactlyInAnyOrder(
            NodeKind.DOCUMENT,
            NodeKind.SECTION,
            NodeKind.CAPABILITY,
            NodeKind.REQUIREMENT,
            NodeKind.SCENARIO,
            NodeKind.CHANGE,
            NodeKind.TERM);
  }

  @Test
  void profileTextBesideTheTreeIsReadBeforeTheBuiltInOfItsName() throws IOException {
    Files.createDirectories(root.resolve("profiles/openspec"));
    Files.writeString(root.resolve("profiles/openspec/profile.yml"), "profile: openspec\n");

    assertThat(new Profiles().text("openspec", root)).isEqualTo("profile: openspec\n");
  }

  @Test
  void builtInProfileTextIsReadWhenTheTreeHoldsNone() {
    assertThat(new Profiles().text("openspec", root)).startsWith("profile: openspec\nversion: 1\n");
  }

  @Test
  void theDefaultProfileIsOpenspec() {
    assertThat(new Profiles().defaultName()).isEqualTo("openspec");
  }

  @Test
  void aProfileHodosDoesNotHaveFailsNamingItAndTheProfilesItHas() {
    assertThatThrownBy(() -> new Profiles().reader("acme", root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage("profile `acme` is not one hodos has; it has: openspec, organization");
  }

  @Test
  void aProfileBesideTheConfigurationIsFoundByItsNameAndListedAmongTheProfilesHodosHas()
      throws IOException {
    Files.createDirectories(root.resolve("profiles/acme"));
    Files.createDirectories(root.resolve("profiles/drafts"));
    Files.writeString(
        root.resolve("profiles/acme/profile.yml"),
        "{profile: acme, version: 1, schema: hodos-profile/1, files: [{id: part, glob: '*.md'}],"
            + " nodes: [{kind: rule, in: part, select: heading}]}");

    assertThat(new Profiles().reader("acme", root).kinds()).contains(NodeKind.RULE);
    assertThatThrownBy(() -> new Profiles().reader("acem", root))
        .hasMessage("profile `acem` is not one hodos has; it has: acme, openspec, organization");
  }

  @Test
  void aProfileBesideTheConfigurationOfAnotherSchemaFailsLoadingNamingIt() throws IOException {
    Files.createDirectories(root.resolve("profiles/acme"));
    Files.writeString(
        root.resolve("profiles/acme/profile.yml"),
        "{profile: acme, version: 1, schema: hodos-profile/9}");

    assertThatThrownBy(() -> new Profiles().reader("acme", root))
        .isInstanceOf(ProfileException.class)
        .hasMessageContaining("/schema")
        .hasMessageContaining("hodos-profile/9");
  }

  @Test
  void hookTheProfileListsAndNoneInstalledFailsLoadingNamingIt() {
    assertThatThrownBy(() ->
            new Profiles()
                .loaded(
                    "acme/profile.yml",
                    "{profile: acme, version: 1, schema: hodos-profile/1,"
                        + " hooks: [delta-headers]}"))
        .isInstanceOf(ProfileException.class)
        .hasMessage(
            "acme/profile.yml: hook `delta-headers` is not installed; installed:"
                + " capability-purpose, change-deltas, fake-drop, scenario-clauses");
  }

  @Test
  void tenThousandMentionsOverTwoHundredFilesAllResolve() {
    assertThat(
            new Profiles()
                .loaded(
                    "acme/profile.yml",
                    """
                    {profile: acme, version: 1, schema: hodos-profile/1,
                    files: [{id: part, glob: '*/*.md'}], scopes: {corpus: {}},
                    namespaces: {requirement: {declared-in: corpus, reach: corpus}},
                    nodes: [{kind: requirement, in: part, select: table-row,
                    id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement}],
                    mentions: [{pattern: '(?P<id>R\\d+)', namespace: requirement, edge: mentions}]}
                    """)
                .read(new TestMentionTreeBuilder(7).files())
                .facts()
                .edges())
        .filteredOn(Edge::resolved)
        .hasSize(10_000);
  }

  @Test
  void mentionBudgetFixtureGeneratedTwiceFromOneSeedIsEqual() {
    assertThat(new TestMentionTreeBuilder(7).files())
        .isEqualTo(new TestMentionTreeBuilder(7).files());
  }
}
