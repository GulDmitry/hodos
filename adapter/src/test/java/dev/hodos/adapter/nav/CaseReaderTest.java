package dev.hodos.adapter.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Origin;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CaseReaderTest {

  @TempDir private Path root;

  @Test
  void emptyGoldMarkedControlIsReadAsControl() {
    Case read =
        new CaseReader()
            .read(
                "nav/abc-1.yml",
                """
                id: abc-1
                task: Which rule holds for secrets?
                gold: []
                class: control
                gap: no requirement covers secrets
                """);

    assertThat(read)
        .isEqualTo(
            new Case(
                "abc-1",
                "Which rule holds for secrets?",
                List.of(),
                CaseClass.CONTROL,
                Optional.empty(),
                Optional.of("no requirement covers secrets"),
                new Origin(Optional.empty(), Optional.empty(), true)));
  }

  @Test
  void caseWithEveryKeyIsReadAsWritten() {
    Case read =
        new CaseReader()
            .read(
                "nav/abc-2.yml",
                """
                id: abc-2
                task: Which rules hold for links and anchors?
                gold: [check#links, check#anchors]
                class: several
                owes: nav#cases
                corpus: hodos
                commit: 0123abc
                draft: false
                """);

    assertThat(read)
        .isEqualTo(
            new Case(
                "abc-2",
                "Which rules hold for links and anchors?",
                List.of("check#links", "check#anchors"),
                CaseClass.SEVERAL,
                Optional.of("nav#cases"),
                Optional.empty(),
                new Origin(Optional.of("hodos"), Optional.of("0123abc"), false)));
  }

  @Test
  void caseNamingItsRowIsReadAsTheSameCaseWithoutIt() {
    CaseReader reader = new CaseReader();

    Case read =
        reader.read(
            "nav/abc-3.yml",
            "{id: abc-3, task: Which rule?, gold: [], class: control, gap: none, row: a test}");

    assertThat(read)
        .isEqualTo(
            reader.read(
                "nav/abc-3.yml",
                "{id: abc-3, task: Which rule?, gold: [], class: control, gap: none}"));
  }

  @Test
  void emptyGoldWithoutControlMarkFailsNamingTheCase() {
    CaseReader reader = new CaseReader();

    assertThatThrownBy(() ->
            reader.read(
                "nav/abc-1.yml",
                "id: abc-1\ntask: Which rule holds?\ngold: []\nclass: single\nowes: nav#cases\n"))
        .isInstanceOf(CaseException.class)
        .hasMessage("case `abc-1` holds no gold and is not marked `class: control`");
  }

  @Test
  void caseWithNeitherOwesNorGapFailsNamingTheCase() {
    CaseReader reader = new CaseReader();

    assertThatThrownBy(() ->
            reader.read(
                "nav/abc-1.yml",
                "id: abc-1\ntask: Which rule holds?\ngold: [check#links]\nclass: single\n"))
        .isInstanceOf(CaseException.class)
        .hasMessage("case `abc-1` names neither `owes` nor `gap`");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "'task: Which?\\nclass: control\\ngap: g\\n' | nav/a.yml: names no `id`",
        "'id: \" \"\\ntask: Which?\\nclass: control\\ngap: g\\n' | nav/a.yml: names no `id`",
        "'id: abc-1\\nclass: control\\ngap: g\\n' | case `abc-1` holds no task",
        "'id: abc-1\\ntask: \" \"\\nclass: control\\ngap: g\\n' | case `abc-1` holds no task",
        "'id: abc-1\\ntask: Which?\\ngap: g\\n' | case `abc-1` names no class of: single, several,"
            + " distractor, control",
        "'id: abc-1\\ntask: Which?\\ngold: [check#a]\\nclass: control\\ngap: g\\n' | case `abc-1`"
            + " is marked `class: control` and names gold",
        "'id: abc-1\\ntask: Which?\\ngold: [check#a]\\nclass: single\\nowes: o\\ngap: g\\n' | case"
            + " `abc-1` names both `owes` and `gap`",
        "'id: abc-1\\ntask: Which?\\ngold: [\" \"]\\nclass: single\\nowes: o\\n' | case `abc-1`"
            + " names a blank gold requirement",
        "'id: abc-1\\ntask: Which?\\ngold: [check#a]\\nclass: single\\nowes: \" \"\\n' | case"
            + " `abc-1` names neither `owes` nor `gap`",
        "'id: abc-1\\ntask: Which?\\nclass: control\\ngap: \" \"\\n' | case `abc-1` names neither"
            + " `owes` nor `gap`"
      })
  void caseBreakingItsShapeFailsNamingWhy(String text, String reason) {
    CaseReader reader = new CaseReader();

    assertThatThrownBy(() -> reader.read("nav/a.yml", text.translateEscapes()))
        .isInstanceOf(CaseException.class)
        .hasMessage(reason);
  }

  @Test
  void keyNoCaseHoldsFailsNamingTheFile() {
    CaseReader reader = new CaseReader();

    assertThatThrownBy(() -> reader.read("nav/a.yml", "id: abc-1\nanswer: check#a\n"))
        .isInstanceOf(CaseException.class)
        .hasMessageStartingWith("nav/a.yml: ")
        .hasMessageContaining("answer");
  }

  @Test
  void everyYamlFileUnderTheDirectoryIsReadAsOneCaseByPath() throws IOException {
    Files.createDirectories(root.resolve("jagt"));
    Files.writeString(root.resolve("jagt/b.yml"), "id: b\ntask: Which?\nclass: control\ngap: g\n");
    Files.writeString(root.resolve("a.yml"), "id: a\ntask: Which?\nclass: control\ngap: g\n");
    Files.writeString(root.resolve("notes.md"), "# Notes\n");

    List<String> ids = new CaseReader().read(root).stream().map(Case::id).toList();

    assertThat(ids).containsExactly("a", "b");
  }

  @Test
  void twoFilesHoldingOneIdFailNamingBoth() throws IOException {
    Files.writeString(root.resolve("a.yml"), "id: a\ntask: Which?\nclass: control\ngap: g\n");
    Files.writeString(root.resolve("b.yml"), "id: a\ntask: Which?\nclass: control\ngap: g\n");
    CaseReader reader = new CaseReader();

    assertThatThrownBy(() -> reader.read(root))
        .isInstanceOf(CaseException.class)
        .hasMessage("case `a` is held by two files: a.yml, b.yml");
  }
}
