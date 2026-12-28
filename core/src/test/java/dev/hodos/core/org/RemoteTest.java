package dev.hodos.core.org;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RemoteTest {

  @ParameterizedTest
  @ValueSource(
      strings = {
        "https://git.example.org/acme/web.git",
        "git@git.example.org:acme/web.git",
        "ssh://git@git.example.org/acme/web/",
        "HTTPS://Git.Example.org/Acme/Web"
      })
  void everySpellingOfOneRemoteGivesOneForm(String written) {
    assertThat(Remote.normalised(written)).isEqualTo("git.example.org/acme/web");
  }
}
