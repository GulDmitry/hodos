package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class AppIndexCommandTest {

  @TempDir private Path root;

  @Test
  void appIndexOverTreeWithAnApiDescriptionWritesItsTaskLinesAndCardsEachStepNamingGraphNode()
      throws IOException {
    Files.createDirectories(root.resolve("api"));
    Files.writeString(root.resolve("hodos.yml"), "layers:\n  openapi: [api/openapi.yaml]\n");
    Files.writeString(
        root.resolve("api/openapi.yaml"),
        """
        openapi: 3.1.0
        paths:
          /orders:
            get:
              summary: list the orders
            post:
              summary: place an order
        """);
    Files.createDirectories(root.resolve("openspec/specs/orders"));
    Files.writeString(
        root.resolve("openspec/specs/orders/spec.md"),
        """
        # orders Specification

        ## Purpose
        Holds the orders.

        ## Requirements

        ### Requirement: An order is placed
        A buyer SHALL place an order and see it listed.
        #### Scenario: A placement
        - **WHEN** the buyer sends `POST /orders`
        - **THEN** `GET /orders` lists it
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine().setOut(new PrintWriter(out)).execute("app-index", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualTo("orders#requirement:an-order-is-placed · An order is placed · write\n");
    assertThat(Files.readString(root.resolve("app-index/app-index.json")))
        .contains("\"node\" : \"#operation:POST /orders\"")
        .contains("\"node\" : \"#operation:GET /orders\"");
    assertThat(
            Files.readString(
                root.resolve("app-index/cards/orders-requirement-an-order-is-placed.md")))
        .contains("1. POST /orders · write\n   WHEN the buyer sends `POST /orders`\n");
  }

  @Test
  void appIndexOverTreeWithNoOperationWritesNothingAndSaysSo() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/orders"));
    Files.writeString(
        root.resolve("openspec/specs/orders/spec.md"),
        "# orders Specification\n\n## Requirements\n\n### Requirement: A\nA SHALL b.\n");
    StringWriter err = new StringWriter();
    CommandLine command = Hodos.commandLine().setErr(new PrintWriter(err));

    int exit = command.execute("app-index", root.toString());

    assertThat(exit).isZero();
    assertThat(err.toString()).contains("no app index was written");
    assertThat(root.resolve("app-index")).doesNotExist();
  }

  @Test
  void appIndexWithOutWritesItsFilesThereAndNoneUnderTheConfiguredFolder() throws IOException {
    Files.createDirectories(root.resolve("api"));
    Files.writeString(root.resolve("hodos.yml"), "layers:\n  openapi: [api/openapi.yaml]\n");
    Files.writeString(
        root.resolve("api/openapi.yaml"),
        "openapi: 3.1.0\npaths:\n  /orders:\n    post:\n      summary: place an order\n");
    Files.createDirectories(root.resolve("openspec/specs/orders"));
    Files.writeString(
        root.resolve("openspec/specs/orders/spec.md"),
        """
        # orders Specification

        ## Requirements

        ### Requirement: An order is placed
        A buyer SHALL place an order with `POST /orders`.
        """);
    Path out = root.resolve("build/tasks");

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(new StringWriter()))
            .execute("app-index", root.toString(), "--out", out.toString());

    assertThat(exit).isZero();
    assertThat(out.resolve("app-index.json")).isRegularFile();
    assertThat(out.resolve("cards/orders-requirement-an-order-is-placed.md")).isRegularFile();
    assertThat(root.resolve("app-index")).doesNotExist();
  }
}
