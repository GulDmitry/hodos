package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.MemoryDeclarations;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecPage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DirectoryTreeTest {

  @TempDir private Path root;

  @Test
  void everyMarkdownFileIsDocumentNamedByItsPathFromTheRoot() throws IOException {
    Files.createDirectories(root.resolve("specs/check"));
    Files.writeString(root.resolve("specs/check/spec.md"), "## Purpose\n[index](../README.md)\n");
    Files.writeString(root.resolve("README.md"), "# hodos\n");
    Files.writeString(root.resolve("notes.txt"), "[not a page](missing.md)\n");
    Files.createDirectories(root.resolve("folder.md"));

    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));

    assertThat(tree.graph().nodes())
        .extracting(Node::id, Node::kind)
        .containsExactly(
            tuple(new CanonicalId("README.md"), NodeKind.DOCUMENT),
            tuple(new CanonicalId("README.md#hodos"), NodeKind.SECTION),
            tuple(new CanonicalId("specs/check/spec.md"), NodeKind.DOCUMENT),
            tuple(new CanonicalId("specs/check/spec.md#purpose"), NodeKind.SECTION));
    assertThat(tree.graph().edges())
        .extracting(Edge::from, Edge::to, edge -> edge.span().firstLine())
        .containsExactly(
            tuple(new CanonicalId("specs/check/spec.md"), new CanonicalId("specs/README.md"), 2));
  }

  @Test
  void whenOnePageOfTenPagesIsAskedThenOneFileIsRead() throws IOException {
    new TestSpecPagesBuilder(root).parts(10).unreadableBut("specs/part1/spec.md");
    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));

    SpecPage page = tree.page("specs/part1/spec.md", new MemoryDeclarations(List.of(), List.of()));

    assertThat(page.nodes()).extracting(node -> node.id().value()).contains("specs/part1/spec.md");
    assertThat(tree.paths()).hasSize(10);
  }

  @Test
  void aHiddenIgnoredOrGeneratedDirectoryOrFileOrLinkToPageOfTheTreeIsNotRead() throws IOException {
    Files.createDirectories(root.resolve(".git/hooks"));
    Files.writeString(root.resolve(".git/hooks/README.md"), "[gone](missing.md)\n");
    Files.writeString(root.resolve(".draft.md"), "[gone](missing.md)\n");
    Files.writeString(root.resolve(".gitignore"), "build/\n");
    Files.createDirectories(root.resolve("build"));
    Files.writeString(root.resolve("build/report.md"), "# Report\n[gone](missing.md)\n");
    Files.writeString(root.resolve(".gitattributes"), "fixtures/** linguist-generated=true\n");
    Files.createDirectories(root.resolve("fixtures"));
    Files.writeString(root.resolve("fixtures/SKILL.md"), "# Skill\n[gone](missing.md)\n");
    Files.writeString(root.resolve("README.md"), "# hodos\n");
    Files.createSymbolicLink(root.resolve("CLAUDE.md"), Path.of("README.md"));

    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));

    assertThat(tree.graph().nodes())
        .extracting(Node::id)
        .containsExactly(new CanonicalId("README.md"), new CanonicalId("README.md#hodos"));
    assertThat(tree.graph().edges()).isEmpty();
  }

  @Test
  void whenFolderHoldsGitFileThenItIsSkippedAsNestedWorktree() throws IOException {
    Files.createDirectories(root.resolve("checkout"));
    Files.writeString(root.resolve("checkout/.git"), "gitdir: elsewhere\n");
    Files.writeString(root.resolve("checkout/README.md"), "# Other\n");
    Files.writeString(root.resolve("README.md"), "# hodos\n");

    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));

    assertThat(tree.sources()).containsOnlyKeys("README.md");
  }

  @Test
  void aFileNestedRuleReIncludesIsRead() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "*.md\n");
    Files.createDirectories(root.resolve("docs"));
    Files.writeString(root.resolve("docs/.gitignore"), "!README.md\n");
    Files.writeString(root.resolve("docs/README.md"), "");
    Files.writeString(root.resolve("docs/notes.md"), "");
    Files.writeString(root.resolve("README.md"), "");

    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));

    assertThat(tree.graph().nodes())
        .extracting(Node::id)
        .containsExactly(new CanonicalId("docs/README.md"));
  }

  @Test
  void aDirectoryInNoRepositoryIsReadWhole() throws IOException {
    Files.writeString(root.resolve(".gitignore"), "build/\n");
    Files.createDirectories(root.resolve("build"));
    Files.writeString(root.resolve("build/report.md"), "");

    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));

    assertThat(tree.graph().nodes())
        .extracting(Node::id)
        .containsExactly(new CanonicalId("build/report.md"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"build/", "build/**", "/build/site/"})
  void theDirectoryGivenIsReadThoughRuleIgnoresIt(String rule) throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), rule + "\n");
    Files.createDirectories(root.resolve("build/site/guide"));
    Files.writeString(root.resolve("build/site/index.md"), "");
    Files.writeString(root.resolve("build/site/guide/start.md"), "");

    DirectoryTree tree =
        new DirectoryTree(root.resolve("build/site"), new Profiles().reader("openspec", root));

    assertThat(tree.graph().nodes())
        .extracting(Node::id)
        .containsExactly(new CanonicalId("guide/start.md"), new CanonicalId("index.md"));
  }

  @Test
  void aRuleBesideTheOneIgnoringTheDirectoryGivenStillApplies() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "build/\ndrafts/\n");
    Files.createDirectories(root.resolve("build/site/drafts"));
    Files.writeString(root.resolve("build/site/index.md"), "");
    Files.writeString(root.resolve("build/site/drafts/plan.md"), "");

    DirectoryTree tree =
        new DirectoryTree(root.resolve("build/site"), new Profiles().reader("openspec", root));

    assertThat(tree.graph().nodes())
        .extracting(Node::id)
        .containsExactly(new CanonicalId("index.md"));
  }

  @Test
  void theTreeHoldsFilesAndDirectoriesInsideAndBesideItsRoot() throws IOException {
    Path specs = Files.createDirectories(root.resolve("openspec/specs"));
    Files.writeString(root.resolve("LICENSE"), "");

    DirectoryTree tree = new DirectoryTree(specs, new Profiles().reader("openspec", root));

    assertThat(tree.holds("../../LICENSE")).isTrue();
    assertThat(tree.holds("..")).isTrue();
    assertThat(tree.holds("check/spec.md")).isFalse();
    assertThat(tree.holds("check\0spec.md")).isFalse();
  }

  @Nested
  class Pages {

    @TempDir private Path root;

    @Test
    void whenPageIsAskedAloneThenItsNodesAreResolvedAgainstEveryDeclaration() throws IOException {
      Files.writeString(root.resolve("README.md"), "# hodos\n");
      DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));

      SpecPage page = tree.page("README.md");

      assertThat(page.nodes()).extracting(node -> node.id().value()).contains("README.md");
    }

    @Test
    void whenPathIsNoPageThenItsPageHoldsNothing() throws IOException {
      Files.writeString(root.resolve("README.md"), "# hodos\n");
      DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));

      SpecPage page = tree.page("missing.md");

      assertThat(page.nodes()).isEmpty();
      assertThat(page.edges()).isEmpty();
    }

    @Test
    void aRootThatCannotBeReadFailsTheRun() {
      DirectoryTree tree =
          new DirectoryTree(root.resolve("missing"), new Profiles().reader("openspec", root));

      assertThatThrownBy(tree::graph).isInstanceOf(UncheckedIOException.class);
    }

    @Test
    void pageGivesItsTextAndNeutralTreeAndOtherPathsGiveNeither() throws IOException {
      Files.writeString(root.resolve("README.md"), "# hodos\n\nOne line.\n");
      Files.writeString(root.resolve("notes.txt"), "text\n");
      Files.createDirectories(root.resolve("docs"));

      DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));

      assertThat(tree.text("README.md")).contains("# hodos\n\nOne line.\n");
      assertThat(tree.document("README.md").orElseThrow().blocks()).hasSize(2);
      assertThat(tree.document("notes.txt")).isEmpty();
      assertThat(tree.text("docs")).isEmpty();
      assertThat(tree.kinds())
          .containsExactlyInAnyOrder(
              NodeKind.DOCUMENT,
              NodeKind.SECTION,
              NodeKind.CAPABILITY,
              NodeKind.REQUIREMENT,
              NodeKind.SCENARIO,
              NodeKind.CHANGE,
              NodeKind.TERM);
    }

    @ParameterizedTest
    @ValueSource(strings = {"manifest.yml", "manifest.yaml"})
    void yamlFileIsReadByTheProfileAndIsNoDocument(String manifest) throws IOException {
      Files.createDirectories(root.resolve("billing"));
      Files.writeString(
          root.resolve("billing").resolve(manifest),
          "prefixes: [{prefix: R, from: 1, to: 9, file: rules.md}]\n");
      Files.writeString(
          root.resolve("billing/rules.md"), "| Id | Rule |\n|----|------|\n| R1 | paid |\n");
      Files.writeString(
          root.resolve("billing/late.md"), "| Id | Rule |\n|----|------|\n| R3 | late |\n");

      DirectoryTree tree =
          new DirectoryTree(
              root,
              new Profiles()
                  .loaded(
                      "acme/profile.yml",
                      """
                      {profile: acme, version: 1, schema: hodos-profile/1,
                      files: [{id: manifest, glob: '*/manifest.y*ml'}, {id: part, glob: '*/*.md'}],
                      scopes: {corpus: {}, folder: {parent: corpus, from: directory}},
                      namespaces: {requirement: {declared-in: folder, reach: corpus,
                      prefixes-from: {file: manifest, path: /prefixes}}},
                      nodes: [{kind: requirement, in: part, select: table-row,
                      id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement}]}
                      """));

      assertThat(tree.graph().diagnostics())
          .extracting(Diagnostic::code, Diagnostic::subject)
          .containsExactly(tuple("range-owner", "R3 is owned by billing/rules.md"));
      assertThat(tree.graph().nodes())
          .extracting(Node::id)
          .doesNotContain(new CanonicalId("billing/" + manifest));
    }

    @Test
    void overlayPageIsHeldReadAndListedInPlaceOfTheDiskAndTheCodeMentionRulesAreTheProfiles()
        throws IOException {
      Files.writeString(root.resolve("README.md"), "# One\n");
      ProfileReader reader =
          new Profiles()
              .loaded(
                  "acme/profile.yml",
                  """
                  {profile: acme, version: 1, schema: hodos-profile/1,
                  files: [{id: page, glob: '**/*.md'}],
                  code-mentions: [{pattern: '(?P<id>R\\d+)', namespace: requirement}]}
                  """);
      DirectoryTree tree =
          new DirectoryTree(root, reader, Map.of("README.md", "# Two\n", "docs/new.md", "# New\n"));

      assertThat(tree.holds("docs/new.md")).isTrue();
      assertThat(tree.text("docs/new.md")).contains("# New\n");
      assertThat(tree.text("README.md")).contains("# Two\n");
      assertThat(tree.sources())
          .containsEntry("README.md", "# Two\n")
          .containsEntry("docs/new.md", "# New\n");
      assertThat(tree.codeMentions()).isNotEmpty().isEqualTo(reader.codeMentions());
    }
  }
}
