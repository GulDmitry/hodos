package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TestsForTest {

  @TempDir private Path directory;

  @Test
  void whenMainClassChangesThenTheTestsImportingItOrNamingItFromItsPackageAreSelected()
      throws IOException {
    TestSourceFilesBuilder files = new TestSourceFilesBuilder(directory);
    Files.writeString(directory.resolve("settings.gradle"), "include 'core'\ninclude 'check'\n");
    files.file("core/build.gradle", "plugins {}\n");
    files.file("check/build.gradle", "dependencies { api project(':core') }\n");
    files.file("core/src/main/java/dev/hodos/Alpha.java", "class Alpha {}");
    files.file(
        "core/src/test/java/dev/hodos/SamePackageTest.java",
        "package dev.hodos;\nclass SamePackageTest { Alpha a; }");
    files.file(
        "check/src/test/java/dev/hodos/check/ImportingTest.java",
        "package dev.hodos.check;\nimport dev.hodos.Alpha;\nclass ImportingTest {}");
    files.file(
        "check/src/test/java/dev/hodos/check/OtherTest.java",
        "package dev.hodos.check;\nclass OtherTest {}");

    assertThat(
            new TestsFor(directory)
                .select(List.of("core/src/main/java/dev/hodos/Alpha.java"))
                .command())
        .isEqualTo(
            "./gradlew :core:test --tests 'dev.hodos.SamePackageTest'"
                + " :check:test --tests 'dev.hodos.check.ImportingTest'");
  }

  @Test
  void whenTestChangesThenItSelectsItself() throws IOException {
    Files.writeString(directory.resolve("settings.gradle"), "include 'core'\n");

    assertThat(
            new TestsFor(directory)
                .select(List.of("core/src/test/java/dev/hodos/AlphaTest.java"))
                .command())
        .isEqualTo("./gradlew :core:test --tests 'dev.hodos.AlphaTest'");
  }

  @Test
  void whenFileIsNamedByTestsPathLiteralThenThatTestIsSelected() throws IOException {
    TestSourceFilesBuilder files = new TestSourceFilesBuilder(directory);
    Files.writeString(directory.resolve("settings.gradle"), "include 'core'\n");
    files.file(
        "core/src/test/java/dev/hodos/DocsTest.java",
        "class DocsTest { String f = \"docs/rules/style.md\"; }");
    files.file("core/src/test/java/dev/hodos/OtherTest.java", "class OtherTest {}");

    assertThat(new TestsFor(directory).select(List.of("docs/rules/style.md")).command())
        .isEqualTo("./gradlew :core:test --tests 'dev.hodos.DocsTest'");
  }

  @Test
  void whenTestStringHoldsOnlyTheBareFileNameThenThatTestIsNotSelected() throws IOException {
    TestSourceFilesBuilder files = new TestSourceFilesBuilder(directory);
    Files.writeString(directory.resolve("settings.gradle"), "include 'core'\n");
    files.file(
        "core/src/test/java/dev/hodos/BareTest.java",
        "class BareTest { String f = \"style.md\"; }");

    assertThat(new TestsFor(directory).select(List.of("docs/rules/style.md")).command())
        .isEqualTo("./gradlew");
  }

  @Test
  void whenMainClassIsReachedByNoTestThenItIsNamed() throws IOException {
    TestSourceFilesBuilder files = new TestSourceFilesBuilder(directory);
    Files.writeString(directory.resolve("settings.gradle"), "include 'core'\n");
    files.file("core/src/main/java/dev/hodos/Lonely.java", "class Lonely {}");
    files.file("core/src/test/java/dev/hodos/OtherTest.java", "class OtherTest {}");

    assertThat(
            new TestsFor(directory)
                .select(List.of("core/src/main/java/dev/hodos/Lonely.java"))
                .unreached())
        .containsExactly("core/src/main/java/dev/hodos/Lonely.java");
  }
}
