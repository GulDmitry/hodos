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

class OrgGenerateCommandTest {

  @TempDir private Path root;

  @Test
  void treeWithNoModelAndNoMountWritesNothingAndSaysSo() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "index: README.md\n");
    StringWriter err = new StringWriter();
    CommandLine command = Hodos.commandLine().setErr(new PrintWriter(err));

    int exit = command.execute("org", "generate", root.toString());

    assertThat(exit).isZero();
    assertThat(err.toString()).contains("nothing was written");
    assertThat(root.resolve("organization")).doesNotExist();
  }

  @Test
  void treeWithOneModelAndOneMountWritesOneStorePerContextAndAnIndexOverThem() throws IOException {
    Files.createDirectories(root.resolve("model"));
    Files.createDirectories(root.resolve("code/api"));
    Files.writeString(
        root.resolve("model/workspace.json"),
        """
        {"model": {"softwareSystems": [{"id": "1", "name": "Shop", "containers": [
          {"id": "2", "name": "Api", "technology": "Spring Boot", "group": "Checkout",
           "properties": {"repository": "git.example.org/acme/api"}}]}]}}
        """);
    Files.writeString(
        root.resolve("code/api/openapi.yaml"),
        """
        openapi: 3.1.0
        paths:
          /orders:
            get:
              summary: list the orders
        """);
    Files.writeString(
        root.resolve("hodos.yml"),
        """
        index: README.md
        layers:
          openapi: [code/api/openapi.yaml]
        org:
          model: model/workspace.json
          mounts:
            api: {path: code/api, module: Shop/Api}
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("org", "generate", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).contains("pages written");
    assertThat(Files.readString(root.resolve("organization/README.md")))
        .contains("[business/checkout](business/checkout/README.md)")
        .contains("[infrastructure/shop](infrastructure/shop/README.md)");
    assertThat(Files.readString(root.resolve("organization/business/checkout/general/facts.md")))
        .contains("`#operation:GET /orders`");
  }

  @Test
  void twoMountsThatCallEachOtherOverHttpAreOneDependsOnLink() throws IOException {
    Files.createDirectories(root.resolve("model"));
    Files.createDirectories(root.resolve("code/shop/src"));
    Files.createDirectories(root.resolve("code/billing/src"));
    Files.writeString(
        root.resolve("model/workspace.json"),
        """
        {"model": {"softwareSystems": [
          {"id": "1", "name": "Shop", "containers": [
            {"id": "2", "name": "ShopApi", "group": "Checkout",
             "properties": {"repository": "git.example.org/acme/shop"}}]},
          {"id": "3", "name": "Billing", "containers": [
            {"id": "4", "name": "BillingApi", "group": "Invoicing",
             "properties": {"repository": "git.example.org/acme/billing"}}]}]}}
        """);
    Files.writeString(
        root.resolve("code/shop/src/Shop.java"),
        """
        class Shop {
          void bill() { restClient.post().uri("/invoices").retrieve(); }
        }
        """);
    Files.writeString(
        root.resolve("code/billing/src/Invoices.java"),
        """
        @RestController
        class Invoices {
          @PostMapping("/invoices")
          void create() {}
        }
        """);
    Files.writeString(
        root.resolve("hodos.yml"),
        """
        index: README.md
        org:
          model: model/workspace.json
          mounts:
            shop: {path: code/shop, module: Shop/ShopApi}
            billing: {path: code/billing, module: Billing/BillingApi}
        """);

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(new StringWriter()))
            .execute("org", "generate", root.toString());

    assertThat(exit).isZero();
    assertThat(
            Files.readString(
                root.resolve("organization/infrastructure/shop/shop-containers/facts.md")))
        .contains(
            "- `#container:Shop/ShopApi` depends on `#container:Billing/BillingApi`:"
                + " POST /invoices");
  }

  @Test
  void twoMountsServingOnePathGiveTwoFactsAndOneRequestMatchingBothJoinsNothing()
      throws IOException {
    Files.createDirectories(root.resolve("model"));
    for (String mount : new String[] {"shop", "billing", "web"}) {
      Files.createDirectories(root.resolve("code/" + mount + "/src"));
    }
    Files.writeString(
        root.resolve("model/workspace.json"),
        """
        {"model": {"softwareSystems": [
          {"id": "1", "name": "Shop", "containers": [
            {"id": "2", "name": "ShopApi", "group": "Checkout",
             "properties": {"repository": "git.example.org/acme/shop"}}]},
          {"id": "3", "name": "Billing", "containers": [
            {"id": "4", "name": "BillingApi", "group": "Invoicing",
             "properties": {"repository": "git.example.org/acme/billing"}}]},
          {"id": "5", "name": "Web", "containers": [
            {"id": "6", "name": "WebApp", "group": "Checkout",
             "properties": {"repository": "git.example.org/acme/web"}}]}]}}
        """);
    String served =
        """
        @RestController
        class Health {
          @GetMapping("/health")
          void health() {}
        }
        """;
    Files.writeString(root.resolve("code/shop/src/Health.java"), served);
    Files.writeString(root.resolve("code/billing/src/Health.java"), served);
    Files.writeString(
        root.resolve("code/web/src/Web.java"),
        """
        class Web {
          void ping() { restClient.get().uri("/health").retrieve(); }
        }
        """);
    Files.writeString(
        root.resolve("hodos.yml"),
        """
        index: README.md
        org:
          model: model/workspace.json
          mounts:
            shop: {path: code/shop, module: Shop/ShopApi}
            billing: {path: code/billing, module: Billing/BillingApi}
            web: {path: code/web, module: Web/WebApp}
        """);
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(new StringWriter()))
            .setErr(new PrintWriter(err))
            .execute("org", "generate", root.toString());

    assertThat(exit).isZero();
    assertThat(err.toString())
        .doesNotContain("duplicate-id")
        .contains("ambiguous-call: GET /health");
    assertThat(Files.readString(root.resolve("organization/business/checkout/general/facts.md")))
        .contains("`#operation:spring:shop/GET /health`")
        .doesNotContain("depends on");
    assertThat(Files.readString(root.resolve("organization/business/invoicing/general/facts.md")))
        .contains("`#operation:spring:billing/GET /health`");
  }

  @Test
  void oneMountPublishingToOneQueueAnotherListensOnIsOneConsumesLink() throws IOException {
    Files.createDirectories(root.resolve("model"));
    Files.createDirectories(root.resolve("code/shop/src"));
    Files.createDirectories(root.resolve("code/billing/src"));
    Files.writeString(
        root.resolve("model/workspace.json"),
        """
        {"model": {"softwareSystems": [
          {"id": "1", "name": "Shop", "containers": [
            {"id": "2", "name": "ShopApi", "group": "Checkout",
             "properties": {"repository": "git.example.org/acme/shop"}}]},
          {"id": "3", "name": "Billing", "containers": [
            {"id": "4", "name": "BillingApi", "group": "Invoicing",
             "properties": {"repository": "git.example.org/acme/billing"}}]}]}}
        """);
    Files.writeString(
        root.resolve("code/shop/src/Shop.java"),
        """
        class Shop {
          void bill() { kafkaTemplate.send("invoices", "x"); }
        }
        """);
    Files.writeString(
        root.resolve("code/billing/src/Invoices.java"),
        """
        class Invoices {
          @KafkaListener(topics = "invoices")
          void on(String message) {}
        }
        """);
    Files.writeString(
        root.resolve("hodos.yml"),
        """
        index: README.md
        org:
          model: model/workspace.json
          mounts:
            shop: {path: code/shop, module: Shop/ShopApi}
            billing: {path: code/billing, module: Billing/BillingApi}
        """);

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(new StringWriter()))
            .execute("org", "generate", root.toString());

    assertThat(exit).isZero();
    assertThat(
            Files.readString(
                root.resolve("organization/infrastructure/billing/billing-containers/facts.md")))
        .contains("- `#container:Billing/BillingApi` consumes `#container:Shop/ShopApi`: invoices");
  }

  @Test
  void onePhpFileThatDoesNotParseIsOneNoticeAndTheOtherIsStillRead() throws IOException {
    Files.createDirectories(root.resolve("model"));
    Files.createDirectories(root.resolve("code/api/src"));
    Files.writeString(
        root.resolve("model/workspace.json"),
        """
        {"model": {"softwareSystems": [{"id": "1", "name": "Shop", "containers": [
          {"id": "2", "name": "Api", "group": "Checkout",
           "properties": {"repository": "git.example.org/acme/api"}}]}]}}
        """);
    Files.writeString(
        root.resolve("code/api/src/Good.php"),
        """
        <?php
        class OrderController {
            #[Route('/orders', methods: ['GET'])]
            public function list() {}
        }
        """);
    Files.writeString(root.resolve("code/api/src/Bad.php"), "<?php\nclass {\n");
    Files.writeString(
        root.resolve("hodos.yml"),
        """
        index: README.md
        org:
          model: model/workspace.json
          mounts:
            api: {path: code/api, module: Shop/Api}
        """);
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(new StringWriter()))
            .setErr(new PrintWriter(err))
            .execute("org", "generate", root.toString());

    assertThat(exit).isZero();
    assertThat(err.toString().lines().filter(line -> line.contains("Bad.php")))
        .containsExactly("unparsed-source: api/src/Bad.php:2 does not parse");
    assertThat(Files.readString(root.resolve("organization/business/checkout/general/facts.md")))
        .contains("/orders");
  }
}
