package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class PublicPagesTest {

  private final CodeBase codeBase;
  private final TreeFiles treeFiles = new TreeFiles();

  PublicPagesTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void noTrackedPageOutsideAgentsFileLinksOrSendsReaderToBacklogFolder() {
    List<String> pages =
        Stream.of(
                Stream.of("README.md", "CONTRIBUTING.md", "ARCHITECTURE.md"),
                treeFiles.under("docs").stream(),
                treeFiles.underIfPresent("site").stream())
            .flatMap(files -> files)
            .filter(file -> file.endsWith(".md") || file.endsWith(".html"))
            .toList();

    assertThat(pages)
        .isNotEmpty()
        .allSatisfy(page -> assertThat(codeBase.text(page)).as(page).doesNotContain("backlog/"));
  }

  @Test
  void readmeDocumentationTableNamesEveryTopLevelDocsPage() {
    List<String> topLevelPages =
        treeFiles.under("docs").stream()
            .filter(file -> file.endsWith(".md") && file.indexOf('/') == file.lastIndexOf('/'))
            .toList();

    assertThat(topLevelPages)
        .isNotEmpty()
        .allSatisfy(
            page -> assertThat(codeBase.text("README.md")).as(page).contains("](" + page + ")"));
  }
}
