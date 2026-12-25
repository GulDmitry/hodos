package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.Configuration;
import dev.hodos.core.model.Finding;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DraftChecksTest {

  @TempDir private Path root;

  @Test
  void draftLineCitingAFactTheGraphLacksIsRefusedNamingEvidence() throws IOException {
    Files.writeString(root.resolve("README.md"), "# Shop\n");
    Files.createDirectories(root.resolve("profiles/orgdraft"));
    try (var profile = getClass().getResourceAsStream("/org-draft/profile.yml")) {
      Files.write(root.resolve("profiles/orgdraft/profile.yml"), profile.readAllBytes());
    }
    Files.writeString(root.resolve("hodos.yml"), "profile: orgdraft\nindex: README.md\n");
    Configuration configuration = new ConfigurationAssembly().configuration(root);
    String page =
        """
        # orders draft requirements

        ### Requirement: List
        <!-- hodos:cites `#operation:GET /nowhere` -->
        The system SHALL list orders.

        #### Scenario: listed
        - **WHEN** a client asks
        - **THEN** the orders return
        """;

    List<Finding> found =
        new DraftChecks(root, configuration, "organization/business/shop/orders/draft.md")
            .judge(page);

    assertThat(found)
        .anySatisfy(finding -> {
          assertThat(finding.gate()).isEqualTo("evidence");
          assertThat(finding.message()).contains("#operation:GET /nowhere");
          assertThat(finding.line()).isEqualTo(3);
        });
  }
}
