package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.port.SpecTree;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class OrgAcceptCommandTest {

  @TempDir private Path root;

  @Test
  void acceptRemovesTheMarkerAndStampsItsLinks() throws IOException {
    Path capability = root.resolve("organization/business/shop/orders");
    Files.createDirectories(capability);
    Files.writeString(root.resolve("README.md"), "# Shop\n");
    Files.writeString(root.resolve("hodos.yml"), "index: README.md\n");
    Files.writeString(
        capability.resolve("draft.md"),
        """
        # orders draft requirements

        ### Requirement: List
        <!-- hodos:draft -->
        <!-- hodos:cites `op:get-orders` -->
        The system SHALL list orders.
        """);
    StringWriter out = new StringWriter();
    CommandLine command = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = command.execute("org", "accept", "List", "--tree", root.toString());

    assertThat(exit).isZero();
    assertThat(capability.resolve("draft.md"))
        .content()
        .doesNotContain("hodos:draft")
        .contains("Specifies: `op:get-orders`");
  }

  @Test
  void acceptedRequirementHoldsOneSpecifiesEdgeToEachCitedFact() throws IOException {
    Path capability = root.resolve("organization/business/shop/orders");
    Files.createDirectories(capability);
    Files.writeString(root.resolve("README.md"), "# Shop\n");
    Files.createDirectories(root.resolve("profiles/orgdraft"));
    try (var profile = getClass().getResourceAsStream("/org-draft/profile.yml")) {
      Files.write(root.resolve("profiles/orgdraft/profile.yml"), profile.readAllBytes());
    }
    Files.writeString(
        root.resolve("openapi.yaml"),
        """
        openapi: 3.1.0
        paths:
          /orders:
            get:
              summary: list the orders
            post:
              summary: place an order
        """);
    Files.writeString(
        root.resolve("hodos.yml"),
        "profile: orgdraft\nindex: README.md\nlayers:\n  openapi: [openapi.yaml]\n");
    Files.writeString(
        capability.resolve("draft.md"),
        """
        # orders draft requirements

        ### Requirement: List
        <!-- hodos:draft -->
        <!-- hodos:cites `#operation:GET /orders` `#operation:POST /orders` -->
        The system SHALL list orders.
        """);

    new CommandLine(new OrgAcceptCommand()).execute("List", "--tree", root.toString());

    ConfigurationAssembly assembly = new ConfigurationAssembly();
    Configuration configuration = assembly.configuration(root);
    DirectoryTree files = assembly.tree(root, assembly.reader(root, configuration));
    SpecTree tree =
        assembly.coded(
            root,
            configuration,
            files,
            assembly.symbols(root, configuration, CacheAssembly.off().declaredTypes()));
    assertThat(tree.graph().edges())
        .filteredOn(edge -> edge.kind() == EdgeKind.SPECIFIES)
        .extracting(edge -> edge.to().value())
        .containsExactlyInAnyOrder("#operation:GET /orders", "#operation:POST /orders");
  }
}
