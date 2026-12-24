package dev.hodos.adapter.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.Budgets;
import dev.hodos.core.config.Caps;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Exemption;
import dev.hodos.core.config.SourceCode;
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
import org.junit.jupiter.params.provider.ValueSource;

class ConfigurationReaderTest {

  @TempDir private Path root;

  @Test
  void aDirectoryWithoutConfigurationFileGivesEveryDefault() {
    assertThat(new ConfigurationReader(new Profiles(), List.of("links", "reachable")).read(root))
        .isEqualTo(
            new Configuration(
                "openspec",
                List.of("README.md"),
                List.of(),
                new Budgets(500, 1200, 40),
                "leak-terms.local.txt",
                Optional.empty(),
                new Caps(200, 8000, 2000, 2000, 2000, 2000, 5),
                new SourceCode(List.of("src/main/java"), new TreeMap<>(), new TreeMap<>())));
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
        caps:
          {summary-chars: 120, flat-index-tokens: 4000, route-tokens: 1000, search-tokens: 900,
           open-tokens: 800, neighbours-tokens: 700, route-capabilities: 3}
        code:
          sources: [core/src/main/java]
          governs: {check: ['check/src/**']}
          symbols: [{word: Class, reason: a commit trailer}]
        """);

    assertThat(new ConfigurationReader(new Profiles(), List.of("links", "reachable")).read(root))
        .isEqualTo(
            new Configuration(
                "acme",
                List.of("AGENTS.md", "README.md"),
                List.of(
                    new Exemption(
                        "backlog/**", List.of("reachable"), "a task is read from the board")),
                new Budgets(200, 900, 30),
                "terms.local.txt",
                Optional.of("openspec/specs/README.md"),
                new Caps(120, 4000, 1000, 900, 800, 700, 3),
                new SourceCode(
                    List.of("core/src/main/java"),
                    new TreeMap<>(Map.of("check", List.of("check/src/**"))),
                    new TreeMap<>(Map.of("Class", "a commit trailer")))));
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
        "'code: {governs: {check: [''a[b'']}}' | governs glob `a[b` is no glob: Missing ']",
        "exempt: [{path: 'a[b', reason: old}] | exemption `a[b` is no glob: Missing ']",
        "exempt: [{path: notes.md, gates: [reachble], reason: old}] | exemption `notes.md` names"
            + " the gate `reachble`, not one hodos has; it has: links, reachable"
      })
  void exemptionLackingReasonPathGlobOrKnownGateExitsTwoNamingIt(String text, String problem)
      throws IOException {
    Path file = Files.writeString(root.resolve("hodos.yml"), text + "\n");
    ConfigurationReader reader =
        new ConfigurationReader(new Profiles(), List.of("links", "reachable"));

    assertThatThrownBy(() -> reader.read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(file + ": " + problem);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "# nothing set yet\n", "---\n"})
  void anEmptyConfigurationFileGivesEveryDefault(String text) throws IOException {
    Files.writeString(root.resolve("hodos.yml"), text);

    assertThat(new ConfigurationReader(new Profiles(), List.of("links", "reachable")).read(root))
        .extracting(Configuration::profile)
        .isEqualTo("openspec");
  }

  @Test
  void aFileNamingProfileGivesThatProfile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "profile: acme\n");

    assertThat(new ConfigurationReader(new Profiles(), List.of("links", "reachable")).read(root))
        .extracting(Configuration::profile)
        .isEqualTo("acme");
  }

  @Test
  void aKeyHodosDoesNotKnowFailsNamingTheKeyAndTheFile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "rots: [AGENTS.md]\n");

    assertThatThrownBy(
            () -> new ConfigurationReader(new Profiles(), List.of("links", "reachable")).read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(
            root.resolve("hodos.yml")
                + ": key `rots` is not one hodos knows; it knows: caps, code, exempt, index,"
                + " leak-terms, node-chars, page-lines, profile, roots, sentence-words");
  }

  @Test
  void aKeyWrittenTwiceFailsNamingTheKeyAndTheFile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "profile: openspec\nprofile: acme\n");

    assertThatThrownBy(
            () -> new ConfigurationReader(new Profiles(), List.of("links", "reachable")).read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageStartingWith(root.resolve("hodos.yml") + ": ")
        .hasMessageContaining("profile");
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
        "'caps: {route-capabilities: 0}' | key `caps.route-capabilities` holds no positive number"
      })
  void aValueOfTheWrongShapeFailsNamingTheKeyAndTheFile(String text, String problem)
      throws IOException {
    Files.writeString(root.resolve("hodos.yml"), text + "\n");

    assertThatThrownBy(
            () -> new ConfigurationReader(new Profiles(), List.of("links", "reachable")).read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(root.resolve("hodos.yml") + ": " + problem);
  }

  @Test
  void aFileThatIsNoYamlFailsNamingTheFile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "profile: \"a\n");

    assertThatThrownBy(
            () -> new ConfigurationReader(new Profiles(), List.of("links", "reachable")).read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageStartingWith(root.resolve("hodos.yml") + ": ");
  }

  @Test
  void aConfigurationFileInParentDirectoryIsNotRead() throws IOException {
    Path tree = Files.createDirectories(root.resolve("tree"));
    Files.writeString(root.resolve("hodos.yml"), "profile: acme\n");

    assertThat(new ConfigurationReader(new Profiles(), List.of("links", "reachable")).read(tree))
        .extracting(Configuration::profile)
        .isEqualTo("openspec");
  }
}
