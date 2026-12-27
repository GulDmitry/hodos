package dev.hodos.adapter.process;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProgramTest {

  private final List<Path> path = List.of(Path.of(System.getProperty("java.home"), "bin"));

  @Nested
  class Output {

    @TempDir private Path folder;

    @Test
    void aProgramsOutputAndExitCodeAreRead() throws IOException {
      Files.writeString(
          folder.resolve("Say.java"),
          "class Say { public static void main(String[] a) { System.out.println(a[0]); } }");

      assertThat(
              new Program("java", path, Duration.ofMinutes(1))
                  .run(folder, List.of("Say.java", "hi")))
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
    void whenRunKeepsNoOutputThenTheRunHoldsNone() {
      assertThat(
              new Program("sh", List.of(Path.of("/bin")), Duration.ofMinutes(1))
                  .run(
                      folder,
                      List.of("-c", "echo noise; exit 3"),
                      new Program.Options("", Map.of(), false)))
          .contains(new Program.Run(3, "", "", false));
    }

    @Test
    void whenCommandRunsWithKeptOutputThenNoFileIsCreatedAndTheOutputIsReturnedWhole() {
      Optional<Program.Run> run =
          new Program("sh", List.of(Path.of("/bin")), Duration.ofMinutes(1))
              .run(
                  folder,
                  List.of(
                      "-c",
                      "ls -1 \"$1\" | grep hodos-sh; head -c 200000 /dev/zero | tr '\\0' x",
                      "sh",
                      System.getProperty("java.io.tmpdir")));

      assertThat(run)
          .hasValueSatisfying(kept -> {
            assertThat(kept.output()).doesNotContain("hodos-sh");
            assertThat(kept.output().replaceAll("[^x]", "")).hasSize(200_000);
          });
    }
  }

  @Nested
  class Input {

    @TempDir private Path folder;

    @Test
    void aProgramReadingItsInputMeetsItsEndAtOnce() throws IOException {
      Files.writeString(
          folder.resolve("Read.java"),
          "class Read { public static void main(String[] a) throws Exception {"
              + " System.out.println(System.in.read()); } }");

      assertThat(new Program("java", path, Duration.ofMinutes(1)).run(folder, List.of("Read.java")))
          .contains(new Program.Run(0, "-1\n", "", false));
    }

    @Test
    void whenRunIsGivenInputThenTheProgramReadsItOnStandardInput() {
      assertThat(
              new Program("sh", List.of(Path.of("/bin")), Duration.ofMinutes(1))
                  .run(
                      folder, List.of("-c", "cat"), new Program.Options("typed\n", Map.of(), true)))
          .contains(new Program.Run(0, "typed\n", "", false));
    }

    @Test
    void whenRunIsGivenEnvironmentEntryThenTheProgramSeesIt() {
      assertThat(
              new Program("sh", List.of(Path.of("/bin")), Duration.ofMinutes(1))
                  .run(
                      folder,
                      List.of("-c", "printf %s \"$HODOS_ENTRY\""),
                      new Program.Options("", Map.of("HODOS_ENTRY", "seen"), true)))
          .contains(new Program.Run(0, "seen", "", false));
    }
  }

  @Nested
  class Lookup {

    @TempDir private Path folder;

    @Test
    void aProgramOnNoPathAnswersNone() {
      assertThat(
              new Program("no-such-program", path, Duration.ofMinutes(1))
                  .run(folder, List.of("--version")))
          .isEqualTo(Optional.empty());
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
                      List.of(
                          folder.resolve("bin"), Path.of(System.getProperty("java.home"), "bin")),
                      Duration.ofMinutes(1))
                  .run(folder, List.of("Say.java", "hi")))
          .contains(new Program.Run(0, "hi\n", "", false));
    }

    @Test
    void whenCommandIsGivenExactlyThenItRunsWithNoPathLookup() {
      assertThat(
              Program.command(List.of("sh", "-c", "echo $0", "named"), Duration.ofMinutes(1))
                  .run(folder, List.of()))
          .contains(new Program.Run(0, "named\n", "", false));
    }
  }

  @Nested
  class Limit {

    @TempDir private Path folder;

    @Test
    void aRunPastItsLimitAnswersStopped() throws IOException {
      Files.writeString(
          folder.resolve("Sleep.java"),
          "class Sleep { public static void main(String[] a) throws Exception {"
              + " Thread.sleep(30000); } }");

      assertThat(
              new Program("java", path, Duration.ofMillis(100)).run(folder, List.of("Sleep.java")))
          .contains(new Program.Run(-1, "", "", true));
    }

    @Test
    void whenRunPassesItsLimitThenItsDescendantsAreKilledAndTheRunIsStopped() throws IOException {
      Path pid = folder.resolve("pid");

      assertThat(
              new Program("sh", List.of(Path.of("/bin")), Duration.ofSeconds(1))
                  .run(folder, List.of("-c", "sleep 30 & echo $! > pid; wait")))
          .contains(new Program.Run(-1, "", "", true));
      assertThat(
              ProcessHandle.of(Long.parseLong(Files.readString(pid).strip()))
                  .map(ProcessHandle::onExit))
          .satisfiesAnyOf(
              gone -> assertThat(gone).isEmpty(),
              exiting -> assertThat(exiting.get()).succeedsWithin(Duration.ofSeconds(10)));
    }
  }
}
