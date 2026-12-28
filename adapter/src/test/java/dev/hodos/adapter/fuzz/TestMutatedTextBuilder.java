package dev.hodos.adapter.fuzz;

import static java.nio.charset.StandardCharsets.UTF_8;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;

public final class TestMutatedTextBuilder {

  public static final String CONFIGURATION =
      """
      profile: openspec
      reach: {roots: [README.md], index: [docs/index.md]}
      budgets: {page-lines: 300, node-chars: 900, sentence-words: 30}
      markers: [FIXME, TODO]
      meaning: {floor: 0.5}
      """;

  public static final String STORED =
      """
      {"findings": [{"gate": "links", "path": "a.md", "message": "x"}],
      "stamps": [{"from": "a.md", "to": "b.md", "kind": "k", "fingerprint": "f"}],
      "checks": [{"model": "m", "prompt": "p", "recall": 0.5, "precision": 0.5}],
      "results": {"links": {"findings": []}}, "asked": {"links": true},
      "recommendations": [{"gate": "size", "message": "m"}]}
      """;

  public static final String PAGE =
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

  private final String seed;

  public TestMutatedTextBuilder(String seed) {
    this.seed = seed;
  }

  public Arbitrary<String> build() {
    return Arbitraries.oneOf(Arbitraries.strings().ofMaxLength(300), mutated());
  }

  public Arbitrary<byte[]> bytes() {
    return Arbitraries.oneOf(
        Arbitraries.bytes().array(byte[].class).ofMaxSize(300),
        mutated().map(text -> text.getBytes(UTF_8)));
  }

  private Arbitrary<String> mutated() {
    Arbitrary<Integer> at = Arbitraries.integers().between(0, seed.length());
    return Combinators.combine(at, at, Arbitraries.strings().ofMaxLength(20))
        .as((one, other, noise) ->
            seed.substring(0, Math.min(one, other)) + noise + seed.substring(Math.max(one, other)));
  }
}
