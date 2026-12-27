package dev.hodos.adapter.json;

import static java.nio.charset.StandardCharsets.UTF_8;

import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

class JsonReadersFuzzTest {

  private static final String SEED =
      """
      {"findings": [{"gate": "links", "path": "a.md", "message": "x"}],
      "stamps": [{"from": "a.md", "to": "b.md", "kind": "k", "fingerprint": "f"}],
      "checks": [{"model": "m", "prompt": "p", "recall": 0.5, "precision": 0.5}],
      "results": {"links": {"findings": []}}, "asked": {"links": true},
      "recommendations": [{"gate": "size", "message": "m"}]}
      """;

  @Provide
  Arbitrary<byte[]> files() {
    Arbitrary<Integer> at = Arbitraries.integers().between(0, SEED.length());
    Arbitrary<byte[]> mutated =
        Combinators.combine(at, at, Arbitraries.strings().ofMaxLength(20))
            .as((one, other, noise) ->
                (SEED.substring(0, Math.min(one, other))
                        + noise
                        + SEED.substring(Math.max(one, other)))
                    .getBytes(UTF_8));
    return Arbitraries.oneOf(Arbitraries.bytes().array(byte[].class).ofMaxSize(300), mutated);
  }

  @Property(seed = "97")
  boolean whenStoredFileIsAnyBytesThenEachReaderGivesValueOrMiss(@ForAll("files") byte[] bytes)
      throws IOException {
    Path root = Files.createTempDirectory("hodos-fuzz");
    Path stamps = root.resolve("hodos-stamps.json");
    Path baseline = root.resolve("hodos-baseline.json");
    Path precision = root.resolve("hodos-model-check.json");
    Path mutants = root.resolve("mutants.json");
    for (Path file : new Path[] {stamps, baseline, precision, mutants}) {
      Files.write(file, bytes);
    }
    String text = new String(bytes, UTF_8);
    int refused = 0;
    try {
      new GateResultsJson().read(text);
      new AdviceJson().read(text);
      for (Runnable reader :
          new Runnable[] {
            new StampsFile(root)::read,
            new BaselineFile(root)::read,
            new PrecisionFile(root)::read,
            new MutantFile(mutants)::read
          }) {
        try {
          reader.run();
        } catch (ConfigurationException _) {
          refused++;
        }
      }
      return refused <= 4;
    } finally {
      for (Path file : new Path[] {stamps, baseline, precision, mutants}) {
        Files.delete(file);
      }
      Files.delete(root);
    }
  }
}
