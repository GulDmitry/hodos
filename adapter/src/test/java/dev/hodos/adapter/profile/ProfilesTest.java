package dev.hodos.adapter.profile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.markdown.MarkdownReader;
import dev.hodos.core.config.ConfigurationException;
import org.junit.jupiter.api.Test;

class ProfilesTest {

  @Test
  void theProfileOpenspecGivesTheReaderOfItsFormat() {
    assertThat(new Profiles().reader("openspec")).isInstanceOf(MarkdownReader.class);
  }

  @Test
  void theDefaultProfileIsOpenspec() {
    assertThat(new Profiles().defaultName()).isEqualTo("openspec");
  }

  @Test
  void aProfileHodosDoesNotHaveFailsNamingItAndTheProfilesItHas() {
    assertThatThrownBy(() -> new Profiles().reader("acme"))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage("profile `acme` is not one hodos has; it has: openspec");
  }
}
