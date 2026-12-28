package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LeakTermsTest {

  @TempDir private Path root;

  @Test
  void ignoredTermsFileGivesEveryTermButBlanksAndComments() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "*.local.txt\n");
    Files.writeString(root.resolve("leak-terms.local.txt"), "# invented\nACME\n\n  Initech \n");

    assertThat(new LeakTerms(root).read("leak-terms.local.txt")).containsExactly("ACME", "Initech");
  }

  @Test
  void absentTermsFileGivesNoTerm() {
    assertThat(new LeakTerms(root).read("leak-terms.local.txt")).isEmpty();
  }

  @Test
  void termsFileTheIgnoreRulesDoNotMatchFailsNamingIt() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve("leak-terms.local.txt"), "ACME\n");

    assertThatThrownBy(() -> new LeakTerms(root).read("leak-terms.local.txt"))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(
            root.resolve("leak-terms.local.txt")
                + ": the leak terms file is not ignored by git, so its terms would be tracked");
  }
}
