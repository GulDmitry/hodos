package dev.hodos.adapter.config;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

class ConfigurationReaderFuzzTest {

  private static final String SEED =
      """
      profile: openspec
      reach: {roots: [README.md], index: [docs/index.md]}
      budgets: {page-lines: 300, node-chars: 900, sentence-words: 30}
      markers: [FIXME, TODO]
      meaning: {floor: 0.5}
      """;

  @Provide
  Arbitrary<String> files() {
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
  boolean whenHodosYmlIsAnyTextThenTheReaderGivesConfigurationOrRefusal(
      @ForAll("files") String text) throws IOException {
    Path root = Files.createTempDirectory("hodos-fuzz");
    Path file = root.resolve("hodos.yml");
    Files.writeString(file, text);
    try {
      new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size")).read(root);
      return true;
    } catch (ConfigurationException _) {
      return true;
    } finally {
      Files.delete(file);
      Files.delete(root);
    }
  }
}
