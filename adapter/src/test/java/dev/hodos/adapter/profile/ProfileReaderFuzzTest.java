package dev.hodos.adapter.profile;

import dev.hodos.core.config.ConfigurationException;
import java.util.Map;
import java.util.TreeMap;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

class ProfileReaderFuzzTest {

  private static final String SEED =
      """
      # Rules

      | Id | Rule |
      |----|------|
      | R1 | paid once |

      - see [late](late.md#top) and R1

      ```java
      int x;
      ```

      > quote `code` **bold**
      """;

  private static final String PROFILE =
      """
      {profile: fuzz, version: 1, schema: hodos-profile/1,
      files: [{id: part, glob: '*.md'}],
      scopes: {corpus: {}}, namespaces: {requirement: {declared-in: corpus, reach: corpus}},
      nodes: [{kind: requirement, in: part, select: table-row,
      id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement}],
      mentions: [{pattern: '(?P<id>R\\d+)', namespace: requirement, edge: mentions}]}
      """;

  @Provide
  Arbitrary<String> pages() {
    Arbitrary<Integer> at = Arbitraries.integers().between(0, SEED.length());
    Arbitrary<String> mutated =
        Combinators.combine(at, at, Arbitraries.strings().ofMaxLength(20))
            .as((one, other, noise) ->
                SEED.substring(0, Math.min(one, other))
                    + noise
                    + SEED.substring(Math.max(one, other)));
    return Arbitraries.oneOf(Arbitraries.strings().ofMaxLength(300), mutated);
  }

  @Property(seed = "97")
  boolean whenPageIsAnyTextThenTheReaderGivesGraphOrRefusalNeverAnotherException(
      @ForAll("pages") String page) {
    try {
      new Profiles().loaded("fuzz/profile.yml", PROFILE).read(new TreeMap<>(Map.of("a.md", page)));
      return true;
    } catch (ConfigurationException _) {
      return true;
    }
  }
}
