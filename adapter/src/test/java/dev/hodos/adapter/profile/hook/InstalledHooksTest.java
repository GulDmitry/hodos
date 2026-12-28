package dev.hodos.adapter.profile.hook;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.profile.load.ProfileLoader;
import dev.hodos.core.profile.Profile;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.junit.jupiter.api.Test;

class InstalledHooksTest {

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
