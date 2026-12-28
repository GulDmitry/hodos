package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.cli.compose.ToolKey;
import dev.hodos.core.index.Verb;
import dev.hodos.core.page.Tokens;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.SortedMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class IndexingTest {

  @TempDir private Path root;
  @TempDir private Path small;
  @TempDir private Path large;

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
    String before = TestIndexFolderBuilder.bytes(root);
    Files.writeString(
        api, "{\"openapi\": \"3.1.0\", \"paths\": {\"/a\": {\"get\": {}}, \"/b\": {\"get\": {}}}}");

    Hodos.commandLine().execute("search", "list", "--tree", root.toString());

    assertThat(TestIndexFolderBuilder.bytes(root)).isNotEqualTo(before);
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

    assertThat(Files.readString(root.resolve(".hodos/index/meta.json")))
        .containsPattern("\"tool\" ?: \"" + new ToolKey().value() + "\"");
  }

  @ParameterizedTest
  @EnumSource(Verb.class)
  void whenTheTreeIsTenTimesLargerThenVerbsAnswerPageIsNoLarger(Verb verb) throws IOException {
    new TestGeneratedTreeBuilder(7, 10).write(small);
    new TestGeneratedTreeBuilder(7, 100).write(large);

    TestVerbRunBuilder.Run before = TestVerbRunBuilder.verb(small, verb);
    TestVerbRunBuilder.Run after = TestVerbRunBuilder.verb(large, verb);

    assertThat(after.answer().length())
        .isLessThanOrEqualTo(
            Math.max(before.answer().length(), Tokens.chars(TestVerbRunBuilder.PAGE_TOKENS) + 200));
  }

  @ParameterizedTest
  @EnumSource(Verb.class)
  void
      whenTreeIsTenTimesLargerThenVerbReadsAtMostFourMoreIndexBlocksLookupAndOpensNoMoreSourceFiles(
          Verb verb) throws IOException {
    new TestGeneratedTreeBuilder(7, 10).write(small);
    new TestGeneratedTreeBuilder(7, 100).write(large);

    TestVerbRunBuilder.Run before = TestVerbRunBuilder.verb(small, verb);
    TestVerbRunBuilder.Run after = TestVerbRunBuilder.verb(large, verb);

    assertThat(after.indexReads()).isLessThanOrEqualTo(before.indexReads() + 4 * after.lookups());
    assertThat(after.sourcesOpened().size()).isLessThanOrEqualTo(before.sourcesOpened().size());
  }

  @ParameterizedTest
  @EnumSource(Verb.class)
  void whenTheTreeIsTenTimesLargerThenVerbAllocatesAtMostTwiceTheBytes(Verb verb)
      throws IOException {
    new TestGeneratedTreeBuilder(7, 10).write(small);
    new TestGeneratedTreeBuilder(7, 100).write(large);

    TestVerbRunBuilder.Run before = TestVerbRunBuilder.verb(small, verb);
    TestVerbRunBuilder.Run after = TestVerbRunBuilder.verb(large, verb);

    assertThat(after.allocated()).isLessThanOrEqualTo(2 * before.allocated());
  }

  @Test
  void whenTreeIsTenTimesLargerThenPageGateStillHoldsOnePageAtTime() throws IOException {
    new TestGeneratedTreeBuilder(7, 10).write(small);
    new TestGeneratedTreeBuilder(7, 100).write(large);

    TestVerbRunBuilder.Run before = TestVerbRunBuilder.pageGate(small);
    TestVerbRunBuilder.Run after = TestVerbRunBuilder.pageGate(large);

    assertThat(after.sourcesOpened()).hasSize(101);
    assertThat(after.allocated() / 101).isLessThanOrEqualTo(2 * (before.allocated() / 11));
  }

  @Test
  void
      whenLayersAreConfiguredAndOneSpecPageIsEditedThenOneSegmentIsCompiledAndTheFolderEqualsAFullRebuild()
          throws IOException {
    new TestGeneratedTreeBuilder(7, 10).write(root);
    TestCachedIndexBuilder.layers(root);
    TestCachedIndexBuilder.build(root);
    SortedMap<String, String> before = TestCachedIndexBuilder.segments(root);
    Path page = root.resolve("openspec/specs/capability-3/spec.md");
    Files.writeString(page, Files.readString(page) + "\nA note.\n");
    new TestGeneratedTreeBuilder(7, 10).write(small);
    TestCachedIndexBuilder.layers(small);
    Files.writeString(small.resolve("openspec/specs/capability-3/spec.md"), Files.readString(page));

    TestCachedIndexBuilder.build(root);
    TestCachedIndexBuilder.buildWhole(small);

    assertThat(TestCachedIndexBuilder.compiled(before, TestCachedIndexBuilder.segments(root)))
        .hasSize(1);
    assertThat(TestIndexFolderBuilder.bytes(root)).isEqualTo(TestIndexFolderBuilder.bytes(small));
  }

  @Test
  void whenTheGeneratedTreeIsThreeTimesLargerThenTheColdBuildCompilesThreeTimesTheSegments()
      throws IOException {
    new TestGeneratedTreeBuilder(7, 10).write(small);
    TestCachedIndexBuilder.layers(small);
    new TestGeneratedTreeBuilder(7, 30).write(large);
    TestCachedIndexBuilder.layers(large);

    TestCachedIndexBuilder.build(small);
    TestCachedIndexBuilder.build(large);

    assertThat(TestCachedIndexBuilder.segments(small)).hasSize(13);
    assertThat(TestCachedIndexBuilder.segments(large)).hasSize(33);
  }
}
