package dev.hodos.adapter.profile.lint;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.yaml.StrictYaml;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScopeLintTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '"',
      textBlock =
          """
          {scopes: {corpus: {}}, namespaces: {s: {declared-in: folde, reach: corpus}}} | `folde` | /namespaces/s/declared-in
          {scopes: {corpus: {}, folder: {parent: corpus, from: directory}}, namespaces: {s: {declared-in: corpus, reach: folder}}} | `folder` | /namespaces/s/reach
          {scopes: {corpus: {}}, namespaces: {s: {declared-in: corpus, reach: corpse}}} | `corpse` | /namespaces/s/reach
          {scopes: {a: {parent: b}, b: {parent: a}}} | `a` | /scopes/a/parent
          {scopes: {folder: {parent: corpse}}} | `corpse` | /scopes/folder/parent
          {scopes: {folder: {from: dir}}} | `dir` | /scopes/folder/from
          {scopes: {corpus: {}, folder: {parent: corpus}}} | `folder` | /scopes/folder/from
          {scopes: {corpus: {}}, namespaces: {s: {declared-in: corpus, reach: corpus, prefixes-from: {file: manifest, path: /p}}}} | `manifest` | /namespaces/s/prefixes-from/file
          {scopes: {folder: {from: directory, alias-from: {file: manifest, path: /alias}}}} | `manifest` | /scopes/folder/alias-from/file
          """)
  void scopeOrFileIdNoneDeclaresFailsLoadingNamingIt(String profile, String name, String place) {
    assertThat(new ScopeLint().problems(new StrictYaml().read(profile)))
        .anySatisfy(problem -> assertThat(problem).contains(name, place));
  }
}
