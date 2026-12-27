package dev.hodos.adapter.process;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProgramTest {

  private final List<Path> path = List.of(Path.of(System.getProperty("java.home"), "bin"));
  @TempDir private Path folder;

  @Test
  void aProgramsOutputAndExitCodeAreRead() throws IOException {
    Files.writeString(
        folder.resolve("Say.java"),
        "class Say { public static void main(String[] a) { System.out.println(a[0]); } }");

    assertThat(
            new Program("java", path, Duration.ofMinutes(1)).run(folder, List.of("Say.java", "hi")))
        .contains(new Program.Run(0, "hi\n", "", false));
  }

  @Test
  void aNonZeroExitGivesItsOutputAndItsStandardErrorApart() throws IOException {
    Files.writeString(
        folder.resolve("Fail.java"),
        """
        class Fail {
          public static void main(String[] a) {
            System.err.println("noise");
            System.out.println("kept");
            System.exit(1);
          }
        }
        """);

    assertThat(new Program("java", path, Duration.ofMinutes(1)).run(folder, List.of("Fail.java")))
        .contains(new Program.Run(1, "kept\n", "noise\n", false));
  }

  @Test
  void aProgramOnNoPathAnswersNone() {
    assertThat(
            new Program("no-such-program", path, Duration.ofMinutes(1))
                .run(folder, List.of("--version")))
        .isEqualTo(Optional.empty());
  }

  @Test
  void aRunPastItsLimitAnswersStopped() throws IOException {
    Files.writeString(
        folder.resolve("Sleep.java"),
        "class Sleep { public static void main(String[] a) throws Exception {"
            + " Thread.sleep(30000); } }");

    assertThat(new Program("java", path, Duration.ofMillis(100)).run(folder, List.of("Sleep.java")))
        .contains(new Program.Run(-1, "", "", true));
  }

  @Test
  void aFolderNamedAsTheProgramOnAnEarlierPathEntryIsPassedOver() throws IOException {
    Files.createDirectories(folder.resolve("bin/java"));
    Files.writeString(
        folder.resolve("Say.java"),
        "class Say { public static void main(String[] a) { System.out.println(a[0]); } }");

    assertThat(
            new Program(
                    "java",
                    List.of(folder.resolve("bin"), Path.of(System.getProperty("java.home"), "bin")),
                    Duration.ofMinutes(1))
                .run(folder, List.of("Say.java", "hi")))
        .contains(new Program.Run(0, "hi\n", "", false));
  }

  @Test
  void aProgramReadingItsInputMeetsItsEndAtOnce() throws IOException {
    Files.writeString(
        folder.resolve("Read.java"),
        "class Read { public static void main(String[] a) throws Exception {"
            + " System.out.println(System.in.read()); } }");

    assertThat(new Program("java", path, Duration.ofMinutes(1)).run(folder, List.of("Read.java")))
        .contains(new Program.Run(0, "-1\n", "", false));
  }
}
