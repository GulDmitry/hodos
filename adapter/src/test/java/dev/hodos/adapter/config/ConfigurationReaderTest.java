package dev.hodos.adapter.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.AgentFiles;
import dev.hodos.core.config.AppIndexSettings;
import dev.hodos.core.config.Budgets;
import dev.hodos.core.config.Caps;
import dev.hodos.core.config.Commands;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.CopyLayers;
import dev.hodos.core.config.Disclosure;
import dev.hodos.core.config.Drift;
import dev.hodos.core.config.Exemption;
import dev.hodos.core.config.Hidden;
import dev.hodos.core.config.Layers;
import dev.hodos.core.config.Navigability;
import dev.hodos.core.config.Reach;
import dev.hodos.core.config.SourceCode;
import dev.hodos.core.config.TokenCaps;
import dev.hodos.core.config.Wording;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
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

    assertThat(read)
        .isEqualTo(
            new Configuration(
                "openspec",
                new Reach(
                    List.of(
                        "**/README.md",
                        "**/index.md",
                        "**/CHANGELOG.md",
                        "**/AGENTS.md",
                        "**/SKILL.md",
                        "**/SECURITY.md",
                        "**/CONTRIBUTING.md",
                        "**/CODE_OF_CONDUCT.md",
                        "**/SUPPORT.md",
                        "**/specs/*/spec.md",
                        "**/changes/*/*.md"),
                    Optional.empty(),
                    List.of(),
                    Optional.empty(),
                    new Navigability(false, 50)),
                List.of(
                    new Exemption(
                        "**/changes/archive/**",
                        List.of(),
                        "an archived change is the record of a past delta, never edited"),
                    new Exemption(
                        "**/CHANGELOG.md",
                        List.of("size"),
                        "a changelog grows by a section per release, its entries often written by a"
                            + " tool from change files"),
                    new Exemption(
                        "**/fixtures/**",
                        List.of("reachable"),
                        "a fixture is the input its test opens"),
                    new Exemption(
                        "**/src/*/resources/**",
                        List.of("reachable"),
                        "a resource is a file its program opens"),
                    new Exemption(
                        "**/schemas/*/templates/**",
                        List.of("reachable"),
                        "a template is copied into a change, not read in place")),
                new Budgets(500, 1200, 40),
                new Disclosure("leak-terms.local.txt", Hidden.defaults(), AgentFiles.defaults()),
                new Caps(200, 8000, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10),
                new Layers(
                    new SourceCode(List.of("src/main/java"), new TreeMap<>(), new TreeMap<>()),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    new CopyLayers(List.of(), List.of(), List.of(), new TreeMap<>()),
                    List.of()),
                read.nav(),
                read.wording(),
                Commands.none(),
                new Drift(false),
                AppIndexSettings.defaults()));
  }

  @Test
  void theMarkersKeyReplacesTheProfilesList() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "markers: [FIXME]\n");

    Configuration read =
        new ConfigurationReader(new Profiles(), List.of("reachable", "size")).read(root);

    assertThat(read.wording().markers()).containsExactly("FIXME");
    assertThat(read.wording().smells()).containsKey("vague word");
  }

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
          catalogs: ['i18n/*.json']
          routes: [ui/routes.yaml]
        rules: ['rules/*.ttl']
        locales: [en, de]
        enums: {catalogs: {orders.status: order.status}}
        navigability: {gating: true, fan-out: 12}
        hidden: {gating: true}
        markers: [TBD]
        smells: {vague word: [fast]}
        agents: {version: 0.66.2, report: agnix.json}
        commands:
          known: [{runner: gradle, target: test, reason: the java plugin registers it}]
        drift: {gating: true}
        app-index: {path: build/app-index, outward: ['POST /orders/*/send'], irreversible: ['POST /orders/*/void']}
        """);

    Configuration read =
        new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size")).read(root);

    assertThat(read)
        .isEqualTo(
            new Configuration(
                "acme",
                new Reach(
                    List.of("AGENTS.md", "README.md"),
                    Optional.of("docs/site"),
                    List.of("https://example.com/acme/blob/main/"),
                    Optional.of("openspec/specs/README.md"),
                    new Navigability(true, 12)),
                List.of(
                    new Exemption(
                        "backlog/**", List.of("reachable"), "a task is read from the board")),
                new Budgets(200, 900, 30),
                new Disclosure(
                    "terms.local.txt",
                    new Hidden(true, Hidden.defaults().cues(), Hidden.defaults().files()),
                    new AgentFiles(Optional.of("0.66.2"), Optional.of("agnix.json"))),
                new Caps(120, 4000, new TokenCaps(600, 1000, 900, 800, 700), 3, 2, 4),
                new Layers(
                    new SourceCode(
                        List.of("core/src/main/java"),
                        new TreeMap<>(Map.of("check", List.of("check/src/**"))),
                        new TreeMap<>(Map.of("Class", "a commit trailer"))),
                    List.of("api/*.yaml"),
                    List.of("db/*.sql"),
                    List.of("src/**/*.java"),
                    List.of("events/*.yaml"),
                    List.of("api/*.binpb"),
                    new CopyLayers(
                        List.of("i18n/*.json"),
                        List.of("ui/routes.yaml"),
                        List.of("en", "de"),
                        new TreeMap<>(Map.of("orders.status", "order.status"))),
                    List.of("rules/*.ttl")),
                read.nav(),
                new Wording(List.of("TBD"), new TreeMap<>(Map.of("vague word", List.of("fast")))),
                new Commands(
                    List.of(
                        new Commands.KnownTarget(
                            "gradle", "test", "the java plugin registers it"))),
                new Drift(true),
                new AppIndexSettings(
                    "build/app-index",
                    List.of("POST /orders/*/send"),
                    List.of("POST /orders/*/void"))));
  }

  @Test
  void aKnownTargetWithoutAReasonExitsTwo() throws IOException {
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
        "'app-index: {outward: [''a[b'']}' | key `app-index.outward` holds `a[b`, no glob: Missing ']",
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

  @Test
  void aKeyHodosDoesNotKnowFailsNamingTheKeyAndTheFile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "rots: [AGENTS.md]\n");

    assertThatThrownBy(() ->
            new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                .read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(
            root.resolve("hodos.yml")
                + ": key `rots` is not one hodos knows; it knows: agents, app-index, caps, code, commands,"
                + " corpus, drift, embedding, enums, exempt, hidden, index, layers, leak-terms, locales,"
                + " markers, meaning, model, nav, navigability, node-chars, page-lines, profile, proof,"
                + " roots, rules, sentence-words, site-root, site-urls, smells");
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
        "'caps: {route-capabilities: 0}' | key `caps.route-capabilities` holds no positive number",
        "'navigability: {fan-out: 0}' | key `navigability.fan-out` holds no positive number",
        "'nav: {time-limit: 0}' | key `nav.time-limit` holds no positive number",
        "'nav: {arms: [web]}' | key `nav.arms` names `web`, not one of: raw, own, flat, search,"
            + " hybrid, neighbours, tools, mixed, oracle",
        "'nav: {arms: []}' | key `nav.arms` names no arm",
        "'nav: {arms: [flat, oracle, flat]}' | key `nav.arms` names an arm twice",
        "'nav: {price: {input: 0}}' | key `nav.price.input` holds no positive number",
        "'nav: {ceiling: {run: -1}}' | key `nav.ceiling.run` holds no positive number",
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
}
