package dev.hodos.adapter.profile.manifest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.profile.load.ProfileLoader;
import dev.hodos.core.profile.ProfileException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ManifestTest {

  @TempDir private Path root;

  @Test
  void manifestPrefixOfFixedWidthIdPatternIsDeclared() throws IOException {
    Manifest manifest =
        new Manifest(
            new ProfileLoader()
                .load(
                    Files.writeString(
                        root.resolve("profile.yml"),
                        """
                        {profile: acme, version: 1, schema: hodos-profile/1,
                        files: [{id: manifest, glob: '*/manifest.yml', format: yaml},
                        {id: part, glob: '*/*.md'}], scopes: {corpus: {},
                        folder: {parent: corpus, from: directory}},
                        namespaces: {requirement: {declared-in: folder, reach: corpus,
                        prefixes-from: {file: manifest, path: /prefixes}}},
                        nodes: [{kind: requirement, in: part, select: table-row,
                        id: {column: 1, pattern: '^R\\d{3}$'}, namespace: requirement}]}
                        """)));

    assertThat(manifest.read("billing/manifest.yml", "manifest", "prefixes: [R]\n").prefixes())
        .extracting(Prefix::prefix)
        .containsExactly("R");
  }

  @Test
  void manifestPrefixNoNodeRuleDeclaresFailsLoadingNamingIt() throws IOException {
    Manifest manifest =
        new Manifest(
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
                        """)));

    assertThatThrownBy(
            () -> manifest.read("billing/manifest.yml", "manifest", "alias: B\nprefixes: [R, D]\n"))
        .isInstanceOf(ProfileException.class)
        .hasMessageContaining("billing/manifest.yml")
        .hasMessageContaining("`D`")
        .hasMessageNotContaining("`R`");
  }

  @Test
  void manifestEntryNeitherPrefixNorMappingWithPrefixFailsNamingTheEntry() {
    Manifest manifest =
        new Manifest(
            new ProfileLoader()
                .load(
                    "acme/profile.yml",
                    """
                    {profile: acme, version: 1, schema: hodos-profile/1,
                    files: [{id: manifest, glob: '*/manifest.yml', format: yaml},
                    {id: part, glob: '*/*.md'}], scopes: {corpus: {},
                    folder: {parent: corpus, from: directory}},
                    namespaces: {requirement: {declared-in: folder, reach: corpus,
                    prefixes-from: {file: manifest, path: /prefixes}}},
                    nodes: [{kind: requirement, in: part, select: table-row,
                    id: {column: 1}, namespace: requirement}]}
                    """));

    assertThatThrownBy(
            () -> manifest.read("billing/manifest.yml", "manifest", "prefixes: [{from: 1}]\n"))
        .isInstanceOf(ProfileException.class)
        .hasMessage(
            "billing/manifest.yml: entry `{\"from\":1}` is neither a prefix nor a mapping with"
                + " `prefix`");
  }

  @Test
  void folderAliasIsReadFromItsManifestAndPrefixesMapToTheirNamespace() throws IOException {
    Manifest manifest =
        new Manifest(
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
                        """)));

    ManifestFacts facts =
        manifest.read(
            "billing/manifest.yml",
            "manifest",
            """
            alias: Billing
            prefixes:
              - { prefix: R, from: 21, to: 40, file: 04-more-rules.md }
              - { prefix: R, from: 1, to: 20, file: 03-rules.md }
            """);

    assertThat(facts.aliases()).isEqualTo(Map.of("billing", "Billing"));
    assertThat(facts.namespaces("billing/03-rules.md")).isEqualTo(Map.of("R", "requirement"));
  }

  @Test
  void manifestWithoutAliasLeavesTheFolderItsName() throws IOException {
    Manifest manifest =
        new Manifest(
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
                        """)));

    ManifestFacts facts = manifest.read("billing/manifest.yml", "manifest", "prefixes: [R]\n");

    assertThat(facts.aliases()).isEmpty();
  }
}
