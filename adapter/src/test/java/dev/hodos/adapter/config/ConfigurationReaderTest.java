package dev.hodos.adapter.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.fuzz.TestFuzzFolderBuilder;
import dev.hodos.adapter.fuzz.TestMutatedTextBuilder;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Gating;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ConfigurationReaderTest {

  @TempDir private Path root;

  @Test
  void aDirectoryWithoutConfigurationFileGivesEveryDefault() {
    Configuration read =
        new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size")).read(root);

    assertThat(read).isEqualTo(TestConfigurationBuilder.defaults(read));
  }

  @Test
  void theOrgKeyWithNoProfileChoosesTheOrganizationProfile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "org: {}\n");

    Configuration read =
        new ConfigurationReader(new Profiles(), List.of("reachable", "size")).read(root);

    assertThat(read.profile()).isEqualTo("organization");
  }

  @Test
  void theMarkersKeyReplacesTheProfilesList() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "markers: [FIXME]\n");

    Configuration read =
        new ConfigurationReader(new Profiles(), List.of("reachable", "size")).read(root);

    assertThat(read.wording().markers()).containsExactly("FIXME");
  }

  @Test
  void aMeaningFloorOfExactlyOneIsRead() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "meaning: {floor: 1}\n");

    Configuration read =
        new ConfigurationReader(new Profiles(), List.of("reachable", "size")).read(root);

    assertThat(read.nav().advisory().meaning().floor()).isEqualTo(1.0);
  }

  @Test
  void rootsAndExemptionsWrittenLeaveTheProfilesMarkersInForce() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "roots: [AGENTS.md]\nexempt: []\n");

    Configuration read =
        new ConfigurationReader(new Profiles(), List.of("reachable", "size")).read(root);

    assertThat(read.wording().markers()).contains("TBD");
  }

  @ParameterizedTest
  @CsvSource({"''", "'# nothing set yet\n'", "'---\n'"})
  void anEmptyConfigurationFileGivesEveryDefault(String text) throws IOException {
    Files.writeString(root.resolve("hodos.yml"), text);

    assertThat(
            new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                .read(root))
        .extracting(Configuration::profile)
        .isEqualTo("openspec");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {"roots: [AGENTS.md] | AGENTS.md | 5", "profile: acme | README.md | 0"})
  void rootsWrittenReplaceTheProfileDefaultAndProfileWithoutDefaultsRootsTheReadme(
      String text, String roots, int exemptions) throws IOException {
    Files.writeString(root.resolve("hodos.yml"), text + "\n");
    Files.createDirectories(root.resolve("profiles/acme"));
    Files.writeString(
        root.resolve("profiles/acme/profile.yml"),
        "{profile: acme, version: 1, schema: hodos-profile/1}");

    assertThat(
            new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                .read(root))
        .extracting(
            configuration -> configuration.reach().roots(),
            configuration -> configuration.exempt().size())
        .containsExactly(List.of(roots), exemptions);
  }

  @Provide
  Arbitrary<byte[]> files() {
    return new TestMutatedTextBuilder(TestMutatedTextBuilder.CONFIGURATION).bytes();
  }

  @Property(seed = "97")
  boolean whenHodosYmlIsAnyBytesThenTheReaderGivesConfigurationOrRefusal(
      @ForAll("files") byte[] bytes) throws IOException {
    try (TestFuzzFolderBuilder folder = new TestFuzzFolderBuilder()) {
      folder.file("hodos.yml", bytes);
      try {
        new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
            .read(folder.root());
        return true;
      } catch (ConfigurationException _) {
        return true;
      }
    }
  }

  @Nested
  class Failure {

    @TempDir private Path root;

    @Test
    void aKeyHodosDoesNotKnowFailsNamingTheKeyAndTheFile() throws IOException {
      Files.writeString(root.resolve("hodos.yml"), "rots: [AGENTS.md]\n");

      assertThatThrownBy(() ->
              new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                  .read(root))
          .isInstanceOf(ConfigurationException.class)
          .hasMessage(
              root.resolve("hodos.yml")
                  + ": key `rots` is not one hodos knows; it knows: agents, app-index, caps, code,"
                  + " commands, corpus, embedding, enums, exempt, gating, hidden, index,"
                  + " index-summaries, layers, leak-terms, locales, markers, meaning, model, nav,"
                  + " navigability, node-chars, org, page-lines, profile, proof, roots, rules,"
                  + " sentence-words, site-root, site-urls");
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = {
          "profile: [a, b] | key `profile` holds a value of the wrong shape",
          "profile: {a: b} | key `profile` holds a value of the wrong shape",
          "profile: | key `profile` holds no value",
          "- profile | holds no mapping of keys to values",
          "page-lines: 0 | key `page-lines` holds no positive number",
          "'caps: {flat-index-tokens: -1}' | key `caps.flat-index-tokens` holds no positive number",
          "'caps: {route-tokens: 0}' | key `caps.route-tokens` holds no positive number",
          "'caps: {route-capabilities: 0}' | key `caps.route-capabilities`"
              + " holds no positive number",
          "'navigability: {fan-out: 0}' | key `navigability.fan-out` holds no positive number",
          "'nav: {time-limit: 0}' | key `nav.time-limit` holds no positive number",
          "'nav: {arms: [web]}' | key `nav.arms` names `web`, not one of: raw, own, flat, search,"
              + " hybrid, neighbours, tools, mixed, oracle, one-index, two-layers, per-context",
          "'nav: {arms: []}' | key `nav.arms` names no arm",
          "'nav: {arms: [flat, oracle, flat]}' | key `nav.arms` names an arm twice",
          "'nav: {price: {input: 0}}' | key `nav.price.input` holds no positive number",
          "'nav: {ceiling: {run: -1}}' | key `nav.ceiling.run` holds no positive number",
          "'index-summaries: '' ''' | key `index-summaries` holds no path",
          "'meaning: {floor: 0}' | key `meaning.floor` holds no number above 0 and at most 1",
          "'meaning: {floor: 1.5}' | key `meaning.floor` holds no number above 0 and at most 1",
          "'model: {endpoint: ''http://a/v1'', name: m}' | key `model.driver` holds no value",
          "'model: {driver: d, endpoint: ''http://a/v1''}' | key `model.name` holds no value",
          "'model: {driver: d, endpoint: ''a b'', name: m}' | key `model.endpoint` holds `a b`, no"
              + " http or https address",
          "'model: {driver: d, endpoint: ''ftp://a/v1'', name: m}' | key `model.endpoint` holds"
              + " `ftp://a/v1`, no http or https address"
        })
    void aValueOfTheWrongShapeFailsNamingTheKeyAndTheFile(String text, String problem)
        throws IOException {
      Files.writeString(root.resolve("hodos.yml"), text + "\n");

      assertThatThrownBy(() ->
              new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                  .read(root))
          .isInstanceOf(ConfigurationException.class)
          .hasMessage(root.resolve("hodos.yml") + ": " + problem);
    }

    @Test
    void profileDefaultExemptionNamingUnknownGateFailsNamingItAndTheProfile() throws IOException {
      Files.writeString(root.resolve("hodos.yml"), "profile: pages\n");
      Files.createDirectories(root.resolve("profiles/pages"));
      Files.writeString(
          root.resolve("profiles/pages/profile.yml"),
          "{profile: pages, version: 1, schema: hodos-profile/1,"
              + " defaults: {exempt: [{path: old/**, gates: [reachble], reason: old}]}}");

      assertThatThrownBy(() ->
              new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                  .read(root))
          .isInstanceOf(ConfigurationException.class)
          .hasMessage(
              "profile `pages`: exemption `old/**` names the gate `reachble`, not one hodos has;"
                  + " it has: links, reachable, size");
    }

    @ParameterizedTest
    @CsvSource({"'profile: \"a\n'", "'profile: openspec\nprofile: acme\n'"})
    void aFileThatIsNoYamlOrWritesKeyTwiceFailsNamingTheFile(String text) throws IOException {
      Files.writeString(root.resolve("hodos.yml"), text);

      assertThatThrownBy(() ->
              new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                  .read(root))
          .isInstanceOf(ConfigurationException.class)
          .hasMessageStartingWith(root.resolve("hodos.yml") + ": ");
    }

    @Test
    void aConfigurationFileInParentDirectoryIsNotRead() throws IOException {
      Path tree = Files.createDirectories(root.resolve("tree"));
      Files.writeString(root.resolve("hodos.yml"), "profile: acme\n");

      assertThat(
              new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                  .read(tree))
          .extracting(Configuration::profile)
          .isEqualTo("openspec");
    }

    @Test
    void aKnownTargetWithoutOneReasonExitsTwo() throws IOException {
      Path file =
          Files.writeString(
              root.resolve("hodos.yml"), "commands: {known: [{runner: make, target: docs}]}\n");
      ConfigurationReader reader =
          new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"));

      assertThatThrownBy(() -> reader.read(root))
          .isInstanceOf(ConfigurationException.class)
          .hasMessage(file + ": known target `make docs` names no reason");
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = {
          "exempt: [{path: backlog/**}] | exemption `backlog/**` names no reason",
          "exempt: [{path: backlog/**, reason: ' '}] | exemption `backlog/**` names no reason",
          "exempt: [{reason: old}] | an exemption names no path",
          "code: {symbols: [{word: Class}]} | symbol exemption `Class` names no reason",
          "code: {symbols: [{reason: old}]} | a symbol exemption names no word",
          "[profile, roots] | holds no mapping of keys to values",
          "'code: {governs: {check: }}' | key `code.governs.check` holds no value",
          "'code: {governs: {check: [''a[b'']}}' | glob `a[b` of `code.governs.check` is no glob:"
              + " Missing ']",
          "exempt: [{path: 'a[b', reason: old}] | exemption `a[b` is no glob: Missing ']",
          "'app-index: {outward: [''a[b'']}' | key `app-index.outward` holds `a[b`, no glob:"
              + " Missing ']",
          "'app-index: {path: '' ''}' | key `app-index.path` holds no folder",
          "exempt: [{path: notes.md, gates: [reachble], reason: old}] | exemption `notes.md` names"
              + " the gate `reachble`, not one hodos has; it has: links, reachable, size"
        })
    void exemptionLackingReasonPathGlobOrKnownGateExitsTwoNamingIt(String text, String problem)
        throws IOException {
      Path file = Files.writeString(root.resolve("hodos.yml"), text + "\n");
      ConfigurationReader reader =
          new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"));

      assertThatThrownBy(() -> reader.read(root))
          .isInstanceOf(ConfigurationException.class)
          .hasMessage(file + ": " + problem);
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = {
          "'org: {mounts: {web: {module: x}}}' | key `org.mounts.web.path` holds no folder",
          "'org: {ignore: [''a[b'']}' | key `org.ignore` holds `a[b`, no glob: Missing ']",
          "'org: {model: '' ''}' | key `org.model` holds no text",
          "'org: {out: '' ''}' | key `org.out` holds no text",
          "'org: {mounts: {web: {path: x, module: '' ''}}}' | key `org.mounts.web.module` holds no"
              + " text",
          "'org: {mounts: {web: {path: x, reason: '' ''}}}'"
              + " | key `org.mounts.web.reason` holds no text",
          "'org: {gating: [layers]}' | key `org.gating` is no key; the top-level key `gating`"
              + " lists the gates"
        })
    void organizationKeyWithoutItsFolderGlobOrTextExitsTwoNamingIt(String text, String problem)
        throws IOException {
      Path file = Files.writeString(root.resolve("hodos.yml"), text + "\n");
      ConfigurationReader reader =
          new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"));

      assertThatThrownBy(() -> reader.read(root))
          .isInstanceOf(ConfigurationException.class)
          .hasMessageStartingWith(file.toString())
          .hasMessageEndingWith(problem);
    }
  }

  @Nested
  class GatingKey {

    @TempDir private Path root;

    @Test
    void whenGatingNamesAnAdvisoryGateThenThatGateIsSetGating() throws IOException {
      Files.writeString(root.resolve("hodos.yml"), "gating: [patterns, hidden]\n");

      Gating gating =
          new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
              .read(root)
              .gating();

      assertThat(gating.sets("patterns")).isTrue();
      assertThat(gating.sets("hidden")).isTrue();
      assertThat(gating.sets("layers")).isFalse();
    }

    @Test
    void whenGatingNamesGateThatIsNeverAdvisoryThenReadingFailsNamingTheKeyAndTheSeven()
        throws IOException {
      Path file = Files.writeString(root.resolve("hodos.yml"), "gating: [links]\n");
      ConfigurationReader reader =
          new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"));

      assertThatThrownBy(() -> reader.read(root))
          .isInstanceOf(ConfigurationException.class)
          .hasMessage(
              file
                  + ": key `gating` names `links`, none of [hidden, drift, navigability,"
                  + " meaning, architecture, layers, patterns]");
    }

    @ParameterizedTest
    @CsvSource({
      "drift: {gating: true}, drift",
      "hidden: {gating: true}, hidden.gating",
      "navigability: {gating: true}, navigability.gating",
      "meaning: {gating: true}, meaning.gating"
    })
    void whenKeyOfGateHoldsGatingThenReadingFailsNamingTheTopLevelKey(String text, String key)
        throws IOException {
      Path file = Files.writeString(root.resolve("hodos.yml"), text + "\n");
      ConfigurationReader reader =
          new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"));

      assertThatThrownBy(() -> reader.read(root))
          .isInstanceOf(ConfigurationException.class)
          .hasMessage(
              file + ": key `" + key + "` is no key; the top-level key `gating` lists the gates");
    }
  }

  @Nested
  class Keys {

    @TempDir private Path root;

    @Test
    void aFileSettingEveryKeyGivesThoseValues() throws IOException {
      Files.writeString(
          root.resolve("hodos.yml"),
          """
          profile: acme
          roots: [AGENTS.md, README.md]
          exempt:
            - path: backlog/**
              gates: [reachable]
              reason: a task is read from the board
          page-lines: 200
          node-chars: 900
          sentence-words: 30
          leak-terms: terms.local.txt
          index: openspec/specs/README.md
          site-root: docs/site
          site-urls: ['https://example.com/acme/blob/main/']
          caps:
            {summary-chars: 120, flat-index-tokens: 4000, route-tokens: 1000, search-tokens: 900,
             open-tokens: 800, neighbours-tokens: 700, route-capabilities: 3,
             dense-nodes: 4, index-tokens: 600, route-requirements: 2}
          code:
            sources: [core/src/main/java]
            governs: {check: ['check/src/**']}
            symbols: [{word: Class, reason: a commit trailer}]
          layers:
            openapi: ['api/*.yaml']
            migrations: ['db/*.sql']
            entities: ['src/**/*.java']
            asyncapi: ['events/*.yaml']
            proto: ['api/*.binpb']
            graphql: ['api/*.graphql']
            processes: ['flows/*.bpmn']
            scip: ['index.scip']
            catalogs: ['i18n/*.json']
            routes: [ui/routes.yaml]
          rules: ['rules/*.ttl']
          locales: [en, de]
          enums: {catalogs: {orders.status: order.status}}
          navigability: {fan-out: 12}
          markers: [TBD]
          agents: {version: 0.66.2, report: agnix.json}
          commands:
            known: [{runner: gradle, target: test, reason: the java plugin registers it}]
          app-index: {path: build/app-index, outward: ['POST /orders/*/send'], irreversible: ['POST /orders/*/void']}
          org:
            model: model/workspace.json
            mounts: {shop-web: {path: ../shop-web, module: web, reason: the shop front end}}
            contexts: {ordering: ['cart-*']}
            out: org
            ignore: ['**/legacy/**']
          gating: [hidden, drift, navigability, layers]
          """);

      Configuration read =
          new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size")).read(root);

      assertThat(read).isEqualTo(TestConfigurationBuilder.everyKey(read));
    }
  }
}
