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

  private void write(String file, String text) throws IOException {
    Files.createDirectories(directory.resolve(file).getParent());
    Files.writeString(directory.resolve(file), text);
  }

  @Test
  void whenMainClassChangesThenTheTestsImportingItOrNamingItFromItsPackageAreSelected()
      throws IOException {
    Files.writeString(directory.resolve("settings.gradle"), "include 'core'\ninclude 'check'\n");
    write("core/build.gradle", "plugins {}\n");
    write("check/build.gradle", "dependencies { api project(':core') }\n");
    write("core/src/main/java/dev/hodos/Alpha.java", "class Alpha {}");
    write(
        "core/src/test/java/dev/hodos/SamePackageTest.java",
        "package dev.hodos;\nclass SamePackageTest { Alpha a; }");
    write(
        "check/src/test/java/dev/hodos/check/ImportingTest.java",
        "package dev.hodos.check;\nimport dev.hodos.Alpha;\nclass ImportingTest {}");
    write(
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
    Files.writeString(directory.resolve("settings.gradle"), "include 'core'\n");
    write(
        "core/src/test/java/dev/hodos/DocsTest.java",
        "class DocsTest { String f = \"docs/rules/style.md\"; }");
    write("core/src/test/java/dev/hodos/OtherTest.java", "class OtherTest {}");

    assertThat(new TestsFor(directory).select(List.of("docs/rules/style.md")).command())
        .isEqualTo("./gradlew :core:test --tests 'dev.hodos.DocsTest'");
  }

  @Test
  void whenMainClassIsReachedByNoTestThenItIsNamed() throws IOException {
    Files.writeString(directory.resolve("settings.gradle"), "include 'core'\n");
    write("core/src/main/java/dev/hodos/Lonely.java", "class Lonely {}");
    write("core/src/test/java/dev/hodos/OtherTest.java", "class OtherTest {}");

    assertThat(
            new TestsFor(directory)
                .select(List.of("core/src/main/java/dev/hodos/Lonely.java"))
                .unreached())
        .containsExactly("core/src/main/java/dev/hodos/Lonely.java");
  }
}
