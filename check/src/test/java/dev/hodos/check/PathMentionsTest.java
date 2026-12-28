package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PathMentionsTest {

  private final Set<String> documents =
      Set.of(
          "docs/README.md",
          "docs/notes.md",
          "docs/work/abc-42/plan.md",
          "docs/work/abc-42/deep/log.md",
          "roles/triage/design.md",
          "roles/triage/brief.md",
          "work/abc-42/plan.md");

  @ParameterizedTest
  @CsvSource({
    "notes.md, docs/notes.md",
    "docs/notes.md, docs/notes.md",
    "roles/<id>/design.md, roles/triage/design.md",
    "./notes.md, docs/notes.md"
  })
  void pathInCodeNamesTheDocumentFromThePageFolderElseTheRoot(String path, String document) {
    assertThat(
            new PathMentions()
                .named(
                    new TestDocumentBuilder("docs/README.md")
                        .item(3, "Read `" + path + "` first.")
                        .build(),
                    documents))
        .containsExactly(document);
  }

  @Test
  void folderTemplateNamesEveryDocumentBelowTheFoldersItMatches() {
    assertThat(
            new PathMentions()
                .named(
                    new TestDocumentBuilder("docs/README.md")
                        .passage(2, "Each `work/<id>/` holds a plan.")
                        .build(),
                    documents))
        .containsExactlyInAnyOrder("docs/work/abc-42/plan.md", "docs/work/abc-42/deep/log.md");
  }

  @Test
  void folderPathWithoutReadmeNamesEveryDocumentBelowIt() {
    assertThat(
            new PathMentions()
                .named(
                    new TestDocumentBuilder("CHANGELOG.md")
                        .item(4, "Added examples under `docs/work/abc-42/`.")
                        .build(),
                    documents))
        .containsExactlyInAnyOrder("docs/work/abc-42/plan.md", "docs/work/abc-42/deep/log.md");
  }

  @ParameterizedTest
  @CsvSource({
    "<name>/notes.md",
    "<id>.md",
    "docs/<id>.md",
    "missing.md",
    "../../outside.md",
    "the notes.md file",
    "notes",
    "''"
  })
  void codeOfPlaceholdersAloneOrNamingNoDocumentNamesNothing(String code) {
    assertThat(
            new PathMentions()
                .named(
                    new TestDocumentBuilder("docs/README.md")
                        .passage(2, "See `" + code + "`.")
                        .build(),
                    documents))
        .isEmpty();
  }

  @Test
  void pathInFencedBlockNamesNothing() {
    assertThat(
            new PathMentions()
                .named(
                    new TestDocumentBuilder("docs/README.md").fenced(2, "docs/notes.md").build(),
                    documents))
        .isEmpty();
  }
}
