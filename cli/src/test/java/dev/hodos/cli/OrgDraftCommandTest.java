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

class OrgDraftCommandTest {

  @TempDir private Path root;

  @Test
  void draftOverOnePrivateTreeWithOneHostedDriverIsRefusedNamingTheKey() throws IOException {
    new TestOrgDraftBuilder(root)
        .write(
            """
            corpus: {private: true}
            model: {driver: anthropic-messages, name: abc-1, endpoint: "https://abc.invalid/v1", key-variable: ABC_KEY}
            """);
    StringWriter err = new StringWriter();
    CommandLine command = Hodos.commandLine().setErr(new PrintWriter(err));

    int exit = command.execute("org", "draft", "orders", "--tree", root.toString());

    assertThat(exit).isNotZero();
    assertThat(err.toString()).contains("corpus.private");
  }

  @Test
  void draftOverOneFactPageListingOneFactTheTreeNoLongerHoldsIsRefusedNamingTheGenerator()
      throws IOException {
    new TestOrgDraftBuilder(root).write("model: {driver: claude-cli, name: abc-1}\n");
    Path page = root.resolve("organization/business/shop/orders/facts.md");
    Files.writeString(
        page,
        TestOrgDraftBuilder.FACTS
            + "\n| Id | Name | Source | Summary |\n|----|------|--------|---------|\n"
            + "| `#field:doctrine:order.total` | doctrine:order.total | `src/Order.php` |  |\n");
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("org", "draft", "orders", "--tree", root.toString());

    assertThat(exit).isNotZero();
    assertThat(err.toString()).contains("`#field:doctrine:order.total`", "hodos org generate");
  }

  @Test
  void draftWritesNothingIntoOneGeneratedPage() throws IOException {
    new TestOrgDraftBuilder(root)
        .write(
            """
            corpus: {private: true}
            model: {driver: anthropic-messages, name: abc-1, endpoint: "https://abc.invalid/v1", key-variable: ABC_KEY}
            """);
    Path capability = root.resolve("organization/business/shop/orders");

    Hodos.commandLine()
        .setErr(new PrintWriter(new StringWriter()))
        .execute("org", "draft", "orders", "--tree", root.toString());

    assertThat(capability.resolve("facts.md")).hasContent(TestOrgDraftBuilder.FACTS);
    assertThat(capability.resolve("draft.md")).doesNotExist();
  }
}
