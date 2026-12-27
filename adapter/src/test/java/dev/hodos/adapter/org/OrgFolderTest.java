package dev.hodos.adapter.org;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.org.render.Page;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OrgFolderTest {

  @Test
  void generateTwiceIsByteEqual(@TempDir Path out) throws IOException {
    List<Page> pages = List.of(new Page("business/a/x/facts.md", "# x\n", "abc"));
    OrgFolder folder = new OrgFolder(out);

    folder.write(pages);
    byte[] first = Files.readAllBytes(out.resolve("business/a/x/facts.md"));
    folder.write(pages);

    assertThat(Files.readAllBytes(out.resolve("business/a/x/facts.md"))).isEqualTo(first);
    assertThat(Files.readString(out.resolve("business/a/x/facts.md")))
        .isEqualTo(Page.MARK + "abc -->\n# x\n");
  }

  @Test
  void writtenIntentBesideGeneratedPageIsNeverOverwritten(@TempDir Path out) throws IOException {
    Files.createDirectories(out.resolve("business/a/x"));
    Files.writeString(out.resolve("business/a/x/spec.md"), "# Written by a person\n");
    Files.writeString(out.resolve("business/a/x/intent.md"), "# Intent\n");

    OrgFolder.Written written =
        new OrgFolder(out)
            .write(
                List.of(
                    new Page("business/a/x/spec.md", "# generated\n", "abc"),
                    new Page("business/a/x/facts.md", "# facts\n", "abc")));

    assertThat(written.kept()).containsExactly("business/a/x/spec.md");
    assertThat(written.written()).containsExactly("business/a/x/facts.md");
    assertThat(Files.readString(out.resolve("business/a/x/spec.md")))
        .isEqualTo("# Written by a person\n");
    assertThat(Files.readString(out.resolve("business/a/x/intent.md"))).isEqualTo("# Intent\n");
  }

  @Test
  void factGoneFromCodeRemovesItsRowAndKeepsThePage(@TempDir Path out) throws IOException {
    OrgFolder folder = new OrgFolder(out);
    folder.write(List.of(new Page("a/facts.md", "| one |\n| two |\n", "f1")));

    folder.write(List.of(new Page("a/facts.md", "| one |\n", "f2")));

    assertThat(Files.readString(out.resolve("a/facts.md")))
        .contains("| one |")
        .doesNotContain("two");
  }

  @Test
  void generatedPageNoFactHoldsAnyMoreIsRemovedWithItsEmptyFolder(@TempDir Path out)
      throws IOException {
    OrgFolder folder = new OrgFolder(out);
    folder.write(
        List.of(
            new Page("a/old/facts.md", "# old\n", "f1"),
            new Page("a/new/facts.md", "# new\n", "f1")));
    Files.writeString(out.resolve("a/new/intent.md"), "# Intent\n");

    OrgFolder.Written written = folder.write(List.of(new Page("a/new/facts.md", "# new\n", "f1")));

    assertThat(written.removed()).containsExactly("a/old/facts.md");
    assertThat(out.resolve("a/old")).doesNotExist();
    assertThat(out.resolve("a/new/intent.md")).exists();
  }

  @Test
  void outputFolderStaysWhenItsLastGeneratedPageIsRemoved(@TempDir Path out) {
    OrgFolder folder = new OrgFolder(out);
    folder.write(List.of(new Page("a/old/facts.md", "# old\n", "f1")));

    folder.write(List.of());

    assertThat(out).exists();
    assertThat(out.resolve("a")).doesNotExist();
  }

  @Test
  void pageLeavingTheOutputFolderIsRefused(@TempDir Path out) {
    assertThatThrownBy(() -> new OrgFolder(out).write(List.of(new Page("../x.md", "x", "f"))))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("../x.md");
  }
}
