package dev.hodos.adapter.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.Advisory;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.CorpusSettings;
import dev.hodos.core.config.Meaning;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.config.NavLimits;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.config.Proving;
import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Variant;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NavKeysTest {

  @TempDir private Path root;

  @Test
  void aDirectoryWithoutConfigurationFileGivesEveryNavigationDefault() {
    assertThat(
            new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                .read(root)
                .nav())
        .isEqualTo(
            new Navigation(
                new NavLimits(12, 40_000, 600),
                Optional.empty(),
                Optional.empty(),
                new CorpusSettings(false, Optional.empty()),
                List.of(ArmSpec.of(Arm.ORACLE)),
                3,
                new Spending(
                    OptionalDouble.empty(),
                    OptionalDouble.empty(),
                    OptionalDouble.empty(),
                    OptionalDouble.empty()),
                new Advisory(new Meaning(false, 0.9), new Proving(List.of(), 600))));
  }

  @Test
  void aFileSettingEveryNavigationKeyGivesThoseValues() throws IOException {
    Files.writeString(
        root.resolve("hodos.yml"),
        """
        nav:
          {hop-limit: 6, token-limit: 9000, time-limit: 120, arms: [flat, oracle], seeds: 5,
           price: {input: 0.25, output: 2}, ceiling: {call: 0.01, run: 3}}
        model:
          {driver: openai-compatible, endpoint: 'http://localhost:11434/v1', name: qwen3:8b,
           local: true, key-variable: ABC_KEY}
        embedding:
          {driver: openai-compatible, endpoint: 'http://localhost:11434/v1',
           name: nomic-embed-text, local: true}
        corpus: {private: true}
        meaning: {gating: true, floor: 0.95}
        proof: {command: [./gradlew, test], time-limit: 900}
        """);

    assertThat(
            new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                .read(root)
                .nav())
        .isEqualTo(
            new Navigation(
                new NavLimits(6, 9000, 120),
                Optional.of(
                    new ModelSettings(
                        "openai-compatible",
                        Optional.of(URI.create("http://localhost:11434/v1")),
                        "qwen3:8b",
                        true,
                        Optional.of("ABC_KEY"),
                        Optional.empty(),
                        Optional.empty())),
                Optional.of(
                    new ModelSettings(
                        "openai-compatible",
                        Optional.of(URI.create("http://localhost:11434/v1")),
                        "nomic-embed-text",
                        true,
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty())),
                new CorpusSettings(true, Optional.empty()),
                List.of(ArmSpec.of(Arm.FLAT), ArmSpec.of(Arm.ORACLE)),
                5,
                new Spending(
                    OptionalDouble.of(0.25),
                    OptionalDouble.of(2),
                    OptionalDouble.of(0.01),
                    OptionalDouble.of(3)),
                new Advisory(
                    new Meaning(true, 0.95), new Proving(List.of("./gradlew", "test"), 900))));
  }

  @Test
  void anArmWithVariantIsReadAsTheArmAndThatVariant() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [tools, tools+prefixed]}\n");

    assertThat(
            new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                .read(root)
                .nav()
                .arms())
        .containsExactly(
            ArmSpec.of(Arm.TOOLS), new ArmSpec(Arm.TOOLS, Optional.of(Variant.PREFIXED)));
  }

  @Test
  void anArmWrittenWithOnlyOneVariantFailsNamingTheEmptyArm() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: ['+prefixed']}\n");

    assertThatThrownBy(() ->
            new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                .read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageContaining("key `nav.arms` names ``, not one of: ");
  }

  @Test
  void anUnknownVariantFailsNamingTheKeyNavArms() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [tools+shiny]}\n");

    assertThatThrownBy(() ->
            new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                .read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageEndingWith(
            "key `nav.arms` names `shiny`, not one of: prefixed, described-today,"
                + " described-example, cap-1000, cap-4000, tree-argument, plain, route-ids,"
                + " open-many, with-index, instructed, entry-line, ids, grouped, terms,"
                + " index-4000, capability-prefix, shortlist, two-level, generated,"
                + " shortlist-expanded, concern, concern-rule");
  }

  @Test
  void aCachePriceNotAboveZeroFailsNamingItsKey() throws IOException {
    Files.writeString(
        root.resolve("hodos.yml"), "nav: {price: {input: 3, output: 15, cache-read: 0}}\n");

    assertThatThrownBy(() ->
            new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                .read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageEndingWith("key `nav.price.cache-read` holds no positive number");
  }
}
