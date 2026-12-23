package dev.hodos.adapter.profile.load;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Scope;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScopesTest {

  @TempDir private Path root;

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
}
