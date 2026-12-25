package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class OrgProfileTest {

  private static final Path EXAMPLE = Path.of(System.getProperty("hodos.root"), "examples/org");

  @TempDir private Path root;

  private static SpecTree tree(Path directory) {
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    Configuration configuration = assembly.configuration(directory);
    DirectoryTree files = assembly.tree(directory, assembly.reader(directory, configuration));
    return assembly.coded(
        directory,
        configuration,
        files,
        assembly.symbols(directory, configuration, CacheAssembly.off().declaredTypes()));
  }

  private static String check(Path directory, String... gates) {
    StringWriter out = new StringWriter();
    CommandLine command = Hodos.commandLine().setOut(new PrintWriter(out));
    String[] arguments = new String[gates.length + 2];
    arguments[0] = "check";
    System.arraycopy(gates, 0, arguments, 1, gates.length);
    arguments[arguments.length - 1] = directory.toString();
    command.execute(arguments);
    return out.toString();
  }

  @Test
  void checkOverTheExampleOrganizationReadsItsStoresAndItsDraftsAsRequirements() {
    SpecTree tree = tree(EXAMPLE);

    assertThat(tree.graph().nodes())
        .filteredOn(node -> node.kind() == NodeKind.CAPABILITY)
        .extracting(node -> node.span().file())
        .contains(
            "organization/business/checkout/checkout/spec.md",
            "organization/infrastructure/shop/shop-containers/spec.md");
    assertThat(tree.graph().nodes())
        .filteredOn(node -> node.kind() == NodeKind.REQUIREMENT)
        .extracting(node -> node.span().file())
        .contains(
            "organization/business/checkout/checkout/draft.md",
            "organization/business/billing/invoice/draft.md");
    assertThat(check(EXAMPLE, "evidence"))
        .contains(
            "organization/business/checkout/checkout/draft.md:12: the requirement is an unaccepted draft");
  }

  @Test
  void acceptedRequirementNamingAnEntityAFieldAndAMessageSpecifiesEachOnce() throws IOException {
    Files.writeString(root.resolve("README.md"), "# Shop\n");
    Files.writeString(
        root.resolve("hodos.yml"),
        """
        index: README.md
        org: {}
        layers:
          processes: [checkout.bpmn]
          migrations: [001_invoice.sql]
          asyncapi: [events.yaml]
        """);
    Files.copy(
        EXAMPLE.resolve("code/shop-api/process/checkout.bpmn"), root.resolve("checkout.bpmn"));
    Files.copy(
        EXAMPLE.resolve("code/billing-invoicing/db/001_invoice.sql"),
        root.resolve("001_invoice.sql"));
    Files.writeString(
        root.resolve("events.yaml"),
        """
        asyncapi: 3.0.0
        channels:
          created:
            address: orders.created
        """);
    Path capability = root.resolve("organization/business/shop/orders");
    Files.createDirectories(capability);
    Files.writeString(
        capability.resolve("draft.md"),
        """
        # orders draft requirements

        ### Requirement: Place an order
        The system SHALL keep a placed order in the checkout process.
        Specifies: `process:checkout` `invoice.number` `orders.created`
        """);

    assertThat(tree(root).graph().edges())
        .filteredOn(edge -> edge.kind() == EdgeKind.SPECIFIES)
        .extracting(edge -> edge.to().value())
        .containsExactlyInAnyOrder(
            "#entity:process:checkout", "#field:schema:invoice.number", "#message:orders.created");
  }

  @Test
  void requirementHeldTwiceByTwoStorePagesIsReportedAtThePageAndLine() throws IOException {
    String page =
        """
        # %s Specification

        ## Purpose

        Holds the order list.

        ## Requirements

        ### Requirement: List orders
        The system SHALL list the orders of a client.

        #### Scenario: listed
        - **WHEN** a client asks
        - **THEN** the orders return
        """;
    Files.writeString(root.resolve("README.md"), "# Shop\n");
    Files.writeString(root.resolve("hodos.yml"), "index: README.md\norg: {}\n");
    Files.createDirectories(root.resolve("organization/business/shop/orders"));
    Files.createDirectories(root.resolve("organization/business/billing/invoices"));
    Files.writeString(
        root.resolve("organization/business/shop/orders/spec.md"), page.formatted("orders"));
    Files.writeString(
        root.resolve("organization/business/billing/invoices/spec.md"), page.formatted("invoices"));

    assertThat(check(root, "duplicates"))
        .contains("organization/business/billing/invoices/spec.md:9: requirements");
  }

  @Test
  void twoStoresHoldingOneCapabilityFolderNameGiveTwoCapabilitiesAndNoDuplicateId()
      throws IOException {
    String page =
        """
        # orders Specification

        ## Purpose

        Holds the order list.

        ## Requirements

        No requirement is written here yet.
        """;
    Files.writeString(root.resolve("README.md"), "# Shop\n");
    Files.writeString(root.resolve("hodos.yml"), "index: README.md\norg: {}\n");
    Files.createDirectories(root.resolve("organization/business/shop/orders"));
    Files.createDirectories(root.resolve("organization/business/billing/orders"));
    Files.writeString(root.resolve("organization/business/shop/orders/spec.md"), page);
    Files.writeString(root.resolve("organization/business/billing/orders/spec.md"), page);

    assertThat(tree(root).graph().nodes())
        .filteredOn(node -> node.kind() == NodeKind.CAPABILITY)
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder("shop#capability:orders", "billing#capability:orders");
    assertThat(check(root, "duplicates")).doesNotContain("duplicate-id");
    assertThat(tree(root).graph().diagnostics())
        .extracting(diagnostic -> diagnostic.code())
        .doesNotContain("duplicate-id");
  }

  @Test
  void exampleOrganizationHoldsItsPlantedFindingsAndNoOther() {
    assertThat(check(EXAMPLE).lines().filter(line -> line.matches(".*\\[[a-z]+\\]$")))
        .extracting(line -> line.substring(line.lastIndexOf('[')))
        .containsExactlyInAnyOrder("[correspondence]", "[duplicates]", "[evidence]");
  }
}
