package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.cli.compose.ToolKey;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class IndexingTest {

  @TempDir private Path root;

  @Test
  void jsonApiDescriptionChangedAfterTheIndexWasWrittenRebuildsTheIndexForTheNextVerb()
      throws IOException {
    Path spec = root.resolve("openspec/specs/orders/spec.md");
    Path api = root.resolve("api/openapi.json");
    Files.createDirectories(spec.getParent());
    Files.createDirectories(api.getParent());
    Files.writeString(
        spec,
        "# orders Specification\n\n## Requirements\n\n### Requirement: List\n`GET /a` lists.\n");
    Files.writeString(root.resolve("hodos.yml"), "layers: {openapi: [api/openapi.json]}\n");
    Files.writeString(api, "{\"openapi\": \"3.1.0\", \"paths\": {\"/a\": {\"get\": {}}}}");
    Hodos.commandLine().execute("index", root.toString());
    byte[] before = Files.readAllBytes(root.resolve(".hodos/index.json"));
    Files.writeString(
        api, "{\"openapi\": \"3.1.0\", \"paths\": {\"/a\": {\"get\": {}}, \"/b\": {\"get\": {}}}}");

    Hodos.commandLine().execute("search", "list", "--tree", root.toString());

    assertThat(Files.readAllBytes(root.resolve(".hodos/index.json"))).isNotEqualTo(before);
  }

  @Test
  void theIndexMetaHoldsTheToolKey() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");

    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute("index", root.toString());

    assertThat(Files.readString(root.resolve(".hodos/index.json")))
        .containsPattern("\"tool\" ?: \"" + new ToolKey().value() + "\"");
  }
}
