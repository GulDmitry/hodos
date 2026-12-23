package dev.hodos.adapter.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ConfigurationReaderTest {

  @TempDir private Path root;

  @Test
  void aDirectoryWithoutConfigurationFileGivesTheProfileOpenspec() {
    assertThat(new ConfigurationReader(new Profiles()).read(root))
        .isEqualTo(new Configuration("openspec"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "# nothing set yet\n", "---\n"})
  void anEmptyConfigurationFileGivesEveryDefault(String text) throws IOException {
    Files.writeString(root.resolve("hodos.yml"), text);

    assertThat(new ConfigurationReader(new Profiles()).read(root))
        .isEqualTo(new Configuration("openspec"));
  }

  @Test
  void aFileNamingProfileGivesThatProfile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "profile: acme\n");

    assertThat(new ConfigurationReader(new Profiles()).read(root))
        .isEqualTo(new Configuration("acme"));
  }

  @Test
  void aKeyHodosDoesNotKnowFailsNamingTheKeyAndTheFile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "rots: [AGENTS.md]\n");

    assertThatThrownBy(() -> new ConfigurationReader(new Profiles()).read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(
            root.resolve("hodos.yml") + ": key `rots` is not one hodos knows; it knows: profile");
  }

  @Test
  void aKeyWrittenTwiceFailsNamingTheKeyAndTheFile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "profile: openspec\nprofile: acme\n");

    assertThatThrownBy(() -> new ConfigurationReader(new Profiles()).read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageStartingWith(root.resolve("hodos.yml") + ": ")
        .hasMessageContaining("profile");
  }

  @ParameterizedTest
  @ValueSource(strings = {"profile: [a, b]\n", "profile: {a: b}\n"})
  void aValueOfTheWrongShapeFailsNamingTheKeyAndTheFile(String text) throws IOException {
    Files.writeString(root.resolve("hodos.yml"), text);

    assertThatThrownBy(() -> new ConfigurationReader(new Profiles()).read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(root.resolve("hodos.yml") + ": key `profile` holds a value of the wrong shape");
  }

  @Test
  void aKeyWithoutValueFailsNamingTheKeyAndTheFile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "profile:\n");

    assertThatThrownBy(() -> new ConfigurationReader(new Profiles()).read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(root.resolve("hodos.yml") + ": key `profile` holds no value");
  }

  @Test
  void aFileThatIsNoMappingFailsNamingTheFile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "- profile\n");

    assertThatThrownBy(() -> new ConfigurationReader(new Profiles()).read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(root.resolve("hodos.yml") + ": holds no mapping of keys to values");
  }

  @Test
  void aFileThatIsNoYamlFailsNamingTheFile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "profile: \"a\n");

    assertThatThrownBy(() -> new ConfigurationReader(new Profiles()).read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageStartingWith(root.resolve("hodos.yml") + ": ");
  }

  @Test
  void aConfigurationFileInParentDirectoryIsNotRead() throws IOException {
    Path tree = Files.createDirectories(root.resolve("tree"));
    Files.writeString(root.resolve("hodos.yml"), "profile: acme\n");

    assertThat(new ConfigurationReader(new Profiles()).read(tree))
        .isEqualTo(new Configuration("openspec"));
  }
}
