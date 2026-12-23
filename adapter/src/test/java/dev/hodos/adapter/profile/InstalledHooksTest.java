package dev.hodos.adapter.profile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.profile.Profile;
import dev.hodos.core.profile.ProfileException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.junit.jupiter.api.Test;

class InstalledHooksTest {

  @Test
  void hookTheProfileListsAndNoneInstalledFailsLoadingNamingIt() {
    assertThatThrownBy(() ->
            new ProfileLoader()
                .reader(
                    "acme/profile.yml",
                    "{profile: acme, version: 1, schema: hodos-profile/1,"
                        + " hooks: [delta-headers]}"))
        .isInstanceOf(ProfileException.class)
        .hasMessage(
            "acme/profile.yml: hook `delta-headers` is not installed; installed:"
                + " capability-purpose, change-deltas, fake-drop, scenario-clauses");
  }

  @Test
  void builtInProfileOpenspecListsThreeInstalledHooksAtMost() throws IOException {
    String text;
    try (InputStream in =
        Objects.requireNonNull(getClass().getResourceAsStream("/profiles/openspec/profile.yml"))) {
      text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
    Profile profile = new ProfileLoader().load("openspec/profile.yml", text);

    assertThat(new InstalledHooks().named("openspec/profile.yml", profile.hooks()))
        .hasSizeLessThanOrEqualTo(3)
        .extracting(Hook::name)
        .containsExactly("capability-purpose", "scenario-clauses", "change-deltas");
  }
}
