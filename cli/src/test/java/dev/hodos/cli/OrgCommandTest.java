package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OrgCommandTest {

  @TempDir private Path root;

  @Test
  void checkOverTheExampleOrganizationReadsItsStoresAndItsDraftsAsRequirements() {
    SpecTree tree = new TestOrgTreeBuilder(TestOrgTreeBuilder.EXAMPLE).tree();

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
    assertThat(new TestOrgTreeBuilder(TestOrgTreeBuilder.EXAMPLE).check("evidence"))
        .contains(
            "organization/business/checkout/checkout/draft.md:12:"
                + " the requirement is an unaccepted draft");
  }

  @Test
  void acceptedRequirementNamingAnEntityOneFieldAndOneMessageSpecifiesEachOnce()
      throws IOException {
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
        TestOrgTreeBuilder.EXAMPLE.resolve("code/shop-api/process/checkout.bpmn"),
        root.resolve("checkout.bpmn"));
    Files.copy(
        TestOrgTreeBuilder.EXAMPLE.resolve("code/billing-invoicing/db/001_invoice.sql"),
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

    assertThat(new TestOrgTreeBuilder(root).tree().graph().edges())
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

    assertThat(new TestOrgTreeBuilder(root).check("duplicates"))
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

    assertThat(new TestOrgTreeBuilder(root).tree().graph().nodes())
        .filteredOn(node -> node.kind() == NodeKind.CAPABILITY)
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder("shop#capability:orders", "billing#capability:orders");
    assertThat(new TestOrgTreeBuilder(root).check("duplicates")).doesNotContain("duplicate-id");
    assertThat(new TestOrgTreeBuilder(root).tree().graph().diagnostics())
        .extracting(Diagnostic::code)
        .doesNotContain("duplicate-id");
  }

  @Test
  void exampleOrganizationHoldsItsPlantedFindingsAndNoOther() {
    assertThat(
            new TestOrgTreeBuilder(TestOrgTreeBuilder.EXAMPLE)
                .check()
                .lines()
                .filter(line -> line.matches(".*\\[[a-z]+\\]$")))
        .extracting(line -> line.substring(line.lastIndexOf('[')))
        .containsExactlyInAnyOrder("[correspondence]", "[duplicates]", "[evidence]");
  }
}
