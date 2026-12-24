package dev.hodos.adapter.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.Origin;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CaseWriterTest {

  @TempDir private Path root;

  @Test
  void writtenCaseReadsBackEqualAndAnExistingFileIsLeftAsItIs() throws IOException {
    Case drafted =
        new Case(
            "abc-42",
            "A reader stops at a bare folder.",
            List.of("check#requirement:links-resolve"),
            CaseClass.SINGLE,
            Optional.of("nav#requirement:cases"),
            Optional.empty(),
            new Origin(Optional.empty(), Optional.of("c0ffee"), true));
    Files.writeString(root.resolve("abc-7.yml"), "accepted\n");
    Case kept =
        new Case(
            "abc-7",
            "Other.",
            List.of(),
            CaseClass.CONTROL,
            Optional.empty(),
            Optional.of("none"),
            new Origin(Optional.empty(), Optional.empty(), true));

    int written = new CaseWriter().write(root, List.of(drafted, kept));

    assertThat(written).isOne();
    assertThat(new CaseReader().read("abc-42.yml", Files.readString(root.resolve("abc-42.yml"))))
        .isEqualTo(drafted);
    assertThat(root.resolve("abc-7.yml")).hasContent("accepted");
  }

  @Test
  void caseNamingItsGapAndCorpusReadsBackEqual() throws IOException {
    Case drafted =
        new Case(
            "abc-43",
            "A reader asks about secrets.",
            List.of("check#requirement:links-resolve"),
            CaseClass.SINGLE,
            Optional.empty(),
            Optional.of("no requirement covers secrets"),
            new Origin(Optional.of("jagt"), Optional.empty(), false));

    new CaseWriter().write(root, List.of(drafted));

    assertThat(new CaseReader().read("abc-43.yml", Files.readString(root.resolve("abc-43.yml"))))
        .isEqualTo(drafted);
  }
}
