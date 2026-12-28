package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProofCommandTest {

  @TempDir private Path root;

  @BeforeEach
  void tree() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/cart"));
    Files.createDirectories(root.resolve("src"));
    Files.writeString(root.resolve("src/Cart.java"), "class Cart {\n  int size = 1;\n}\n");
    Files.writeString(
        root.resolve("hodos.yml"),
        """
        code: {sources: [src]}
        proof:
          command: [sh, -c, "printf '<testsuite><testcase classname=\\"CartTest\\" name=\\"holds\\"/></testsuite>' > TEST-CartTest.xml"]
        """);
    Files.writeString(
        root.resolve("openspec/specs/cart/spec.md"),
        """
        # cart Specification

        ## Purpose
        Holds what the cart holds.

        ## Requirements

        ### Requirement: The cart holds orders
        `Cart` SHALL hold each order added until it is removed.
        #### Scenario: Adding
        - **WHEN** an order is added
        - **THEN** the cart holds it
        #### Scenario: Removing
        - **WHEN** an order is removed
        - **THEN** the cart no longer holds it
        """);
  }

  @Test
  void runGivingTwoScenariosUnpinnedPrintsBothWithTheirMutantsChangesNoTrackedFileAndExitsZero()
      throws IOException {
    Files.createDirectories(root.resolve("hodos-proof"));
    Files.writeString(
        root.resolve("hodos-proof/mutants.json"),
        """
        [{"scenario": "cart#requirement:the-cart-holds-orders/adding",
          "text": "#### Scenario: Adding\\n- **WHEN** an order is added\\n- **THEN** the cart holds it",
          "diff": "diff --git a/src/Cart.java b/src/Cart.java\\n--- a/src/Cart.java\\n+++ b/src/Cart.java\\n@@ -2 +2 @@\\n-  int size = 1;\\n+  int size = 0;\\n"},
         {"scenario": "cart#requirement:the-cart-holds-orders/removing",
          "text": "#### Scenario: Removing\\n- **WHEN** an order is removed\\n- **THEN** the cart no longer holds it",
          "diff": "diff --git a/src/Cart.java b/src/Cart.java\\n--- a/src/Cart.java\\n+++ b/src/Cart.java\\n@@ -2 +2 @@\\n-  int size = 1;\\n+  int size = 2;\\n"}]
        """);
    StringWriter out = new StringWriter();

    int exit = Hodos.commandLine().setOut(new PrintWriter(out)).execute("proof", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .startsWith(
            "unpinned `cart#requirement:the-cart-holds-orders/adding`"
                + " (openspec/specs/cart/spec.md:10): no test fails\n"
                + "    diff --git a/src/Cart.java b/src/Cart.java\n")
        .contains(
            "\nunpinned `cart#requirement:the-cart-holds-orders/removing`"
                + " (openspec/specs/cart/spec.md:13): no test fails\n");
    assertThat(root.resolve("src/Cart.java")).hasContent("class Cart {\n  int size = 1;\n}\n");
  }

  @Test
  void acceptedMutantsAreStoredUnderHodosProofAndTheNextRunReplaysThemWithoutModel()
      throws IOException {
    Files.createDirectories(root.resolve(".hodos/proof"));
    Files.writeString(
        root.resolve(".hodos/proof/mutants.json"),
        """
        [{"scenario": "cart#requirement:the-cart-holds-orders/adding",
          "text": "#### Scenario: Adding\\n- **WHEN** an order is added\\n- **THEN** the cart holds it",
          "diff": "diff --git a/src/Cart.java b/src/Cart.java\\n--- a/src/Cart.java\\n+++ b/src/Cart.java\\n@@ -2 +2 @@\\n-  int size = 1;\\n+  int size = 0;\\n"},
         {"scenario": "cart#requirement:the-cart-holds-orders/removing",
          "text": "#### Scenario: Removing\\n- **WHEN** an order is removed\\n- **THEN** the cart no longer holds it",
          "diff": "diff --git a/src/Cart.java b/src/Cart.java\\n--- a/src/Cart.java\\n+++ b/src/Cart.java\\n@@ -2 +2 @@\\n-  int size = 1;\\n+  int size = 2;\\n"}]
        """);
    Hodos.commandLine()
        .execute(
            "proof", "accept", "cart#requirement:the-cart-holds-orders/adding", root.toString());
    Hodos.commandLine()
        .execute(
            "proof", "accept", "cart#requirement:the-cart-holds-orders/removing", root.toString());

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(new StringWriter()))
            .execute("proof", root.toString());

    assertThat(exit).isZero();
  }
}
